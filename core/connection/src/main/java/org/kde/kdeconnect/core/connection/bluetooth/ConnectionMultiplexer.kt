/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.bluetooth.MultiplexerChannel.Companion.BUFFER_SIZE

/** Sends several streams through [socket], as Bluetooth only gives one: the packets, and each of the payloads. */
class ConnectionMultiplexer(private val socket: BluetoothSocket, dispatchers: AppDispatchers) : Closeable {

    private val channels = mutableMapOf(DefaultChannel to MultiplexerChannel(this, DefaultChannel))
    private val channelsLock = ReentrantLock()

    // Writing can block until the other end reads, so never write while holding [channelsLock]: the listening
    // thread needs it, and if both ends stop reading neither can finish writing.
    private val writeLock = ReentrantLock()
    private var isOpen = true

    init {
        sendProtocolVersion()
        CoroutineScope(dispatchers.connections).launch { listen() }
    }

    @get:Throws(IOException::class)
    val defaultInputStream: InputStream
        get() = getChannelInputStream(DefaultChannel)

    @get:Throws(IOException::class)
    val defaultOutputStream: OutputStream
        get() = getChannelOutputStream(DefaultChannel)

    @Throws(IOException::class)
    fun getChannelInputStream(id: UUID): InputStream = ChannelInputStream(getChannel(id))

    @Throws(IOException::class)
    fun getChannelOutputStream(id: UUID): OutputStream = ChannelOutputStream(getChannel(id))

    @Throws(IOException::class)
    private fun getChannel(id: UUID): MultiplexerChannel =
        channelsLock.withLock { channels[id] } ?: throw IOException("Invalid channel!")

    /** Opens a channel at both ends. Whoever is at the other one needs its id to find it. */
    @Throws(IOException::class)
    fun newChannel(): UUID {
        val id = UUID.randomUUID()
        // Added before telling the other end, which can ask for data as soon as it knows about it
        channelsLock.withLock {
            if (!isOpen) throw IOException("Connection closed!")
            channels[id] = MultiplexerChannel(this, id)
        }
        try {
            writeToSocket(MessageHeader(MessageHeader.OPEN_CHANNEL, id, 0).toBuffer().array())
        } catch (e: IOException) {
            onConnectionBroken()
            throw e
        }
        return id
    }

    @Throws(IOException::class)
    override fun close() {
        channelsLock.withLock {
            socket.close()
            closeAllChannels()
        }
    }

    private fun closeAllChannels() {
        channels.values.forEach(MultiplexerChannel::onClosed)
        channels.clear()
    }

    private fun onConnectionBroken() {
        channelsLock.withLock {
            isOpen = false
            closeAllChannels()
            if (socket.isConnected) {
                try {
                    socket.close()
                } catch (e: IOException) {
                    Log.d(TAG, "The socket was already broken", e)
                }
            }
        }
    }

    // What this end sends

    @Throws(IOException::class)
    private fun sendProtocolVersion() {
        val message = MessageHeader(MessageHeader.PROTOCOL_VERSION, UUID(0, 0), 4).toBuffer()
        message.putShort(PROTOCOL_VERSION.toShort()) // The oldest one that it understands
        message.putShort(PROTOCOL_VERSION.toShort()) // The newest one
        writeToSocket(message.array())
    }

    internal fun closeChannel(id: UUID) {
        channelsLock.withLock { channels.remove(id) } ?: return
        writeOrBreak(MessageHeader(MessageHeader.CLOSE_CHANNEL, id, 0).toBuffer().array())
    }

    /** Asks for as many bytes as there is room for in the buffer of the channel. */
    internal fun requestRead(id: UUID) {
        val message = channelsLock.withLock {
            val channel = channels[id] ?: return
            channel.lock.withLock {
                if (!channel.isOpen) return
                val amount = channel.requestableAmount()
                if (amount <= 0) return
                channel.requestedReadAmount += amount
                channel.lockCondition.signalAll()
                MessageHeader(MessageHeader.READ, id, 2).toBuffer().putShort(amount.toShort())
            }
        }
        writeOrBreak(message.array())
    }

    /** Sends as much as the other end has asked for, and returns how many bytes that was. */
    internal fun write(id: UUID, data: ByteArray, offset: Int, length: Int): Int {
        val count = channelsLock.withLock {
            val channel = channels[id] ?: return 0
            channel.lock.withLock {
                if (!channel.isOpen) return 0
                minOf(channel.freeWriteAmount, length, BUFFER_SIZE).also { channel.freeWriteAmount -= it }
            }
        }
        if (count > 0) {
            val message = MessageHeader(MessageHeader.WRITE, id, count).toBuffer().put(data, offset, count)
            writeOrBreak(message.array())
        }
        return count
    }

    @Throws(IOException::class)
    internal fun flush() {
        if (channelsLock.withLock { isOpen }) {
            writeLock.withLock { socket.outputStream.flush() }
        }
    }

    @Throws(IOException::class)
    private fun writeToSocket(message: ByteArray) {
        writeLock.withLock { socket.outputStream.write(message) }
    }

    private fun writeOrBreak(message: ByteArray) {
        try {
            writeToSocket(message)
        } catch (e: IOException) {
            Log.w(TAG, "Couldn't write to the socket", e)
            onConnectionBroken()
        } catch (e: NullPointerException) {
            // Some versions of Android throw it if the socket is closed meanwhile
            Log.w(TAG, "Couldn't write to the socket", e)
            onConnectionBroken()
        }
    }

    // What the other end sends

    private fun listen() {
        try {
            val reader = MultiplexerReader(socket.inputStream, this)
            while (channelsLock.withLock { isOpen }) {
                reader.readMessage()
            }
        } catch (e: IOException) {
            Log.w(TAG, "The connection is over", e)
            onConnectionBroken()
        }
    }

    internal fun onChannelOpened(id: UUID) {
        channelsLock.withLock { channels[id] = MultiplexerChannel(this, id) }
    }

    internal fun onChannelClosed(id: UUID) {
        channelsLock.withLock { channels.remove(id) }?.onClosed()
    }

    internal fun onReadRequested(id: UUID, amount: Int) {
        channelsLock.withLock {
            val channel = channels[id] ?: return
            channel.lock.withLock {
                channel.freeWriteAmount += amount
                channel.lockCondition.signalAll()
            }
        }
    }

    @Throws(IOException::class)
    internal fun onDataReceived(id: UUID, data: ByteArray) {
        channelsLock.withLock {
            val channel = channels[id] ?: return
            channel.lock.withLock {
                if (channel.requestedReadAmount < data.size) {
                    throw IOException("No outstanding read requests of this length!")
                }
                channel.requestedReadAmount -= data.size
                if (channel.readBuffer.position() + data.size > BUFFER_SIZE) {
                    throw IOException("Shouldn't be getting more data when the buffer is too full!")
                }
                channel.readBuffer.put(data)
                channel.lockCondition.signalAll()
            }
        }
    }

    internal companion object {
        private const val TAG = "ConnectionMultiplexer"
        private val DefaultChannel = UUID.fromString("a0d0aaf4-1072-4d81-aa35-902a954b1266")
        const val PROTOCOL_VERSION = 1
    }
}
