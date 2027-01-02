/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.io.Closeable
import java.io.IOException
import java.nio.ByteBuffer
import java.util.UUID
import java.util.concurrent.locks.Condition
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * One of the channels of a [ConnectionMultiplexer]. Each end only sends as many bytes as the other has asked
 * for, so that a channel nobody reads doesn't block the rest.
 */
internal class MultiplexerChannel(private val multiplexer: ConnectionMultiplexer, val id: UUID) : Closeable {
    val readBuffer: ByteBuffer = ByteBuffer.allocate(BUFFER_SIZE)
    val lock = ReentrantLock()
    val lockCondition: Condition = lock.newCondition()

    var isOpen = true
        private set
    var requestedReadAmount = 0 // Number of bytes we asked for and haven't arrived yet
    var freeWriteAmount = 0 // Number of bytes we can safely send over the channel

    fun available(): Int = lock.withLock { readBuffer.position() }

    /** Waits until there is something to read. Returns -1 once the channel is closed and has been read whole. */
    fun read(b: ByteArray, off: Int, len: Int): Int {
        if (len == 0) return 0
        while (true) {
            val count = lock.withLock {
                val count = minOf(readBuffer.position(), len)
                if (count > 0) {
                    takeFromBuffer(b, off, count)
                } else if (!isOpen) {
                    return -1
                }
                count
            }
            requestMoreIfNeeded()
            if (count > 0) return count
            lock.withLock {
                if (!isOpen) return -1
                if (readBuffer.position() <= 0) {
                    awaitChange()
                }
            }
        }
    }

    /** How much more we can ask for without overflowing the buffer. Call with the lock held. */
    fun requestableAmount(): Int = BUFFER_SIZE - readBuffer.position() - requestedReadAmount

    /** Asks for more before we run out of data, so the other end doesn't have to stop sending. */
    private fun requestMoreIfNeeded() {
        if (lock.withLock { isOpen && requestableAmount() >= MIN_READ_REQUEST }) {
            multiplexer.requestRead(id)
        }
    }

    private fun takeFromBuffer(b: ByteArray, off: Int, count: Int) {
        readBuffer.flip()
        readBuffer.get(b, off, count)
        readBuffer.compact()
    }

    /** Waits until the other end has asked for everything. */
    @Throws(IOException::class)
    fun write(data: ByteArray, off: Int, len: Int) {
        var offset = off
        var length = len
        while (length > 0) {
            lock.withLock {
                while (isOpen && freeWriteAmount == 0) {
                    awaitChange()
                }
                if (!isOpen) throw IOException("Connection closed!")
            }
            val count = multiplexer.write(id, data, offset, length)
            offset += count
            length -= count
        }
    }

    private fun awaitChange() {
        try {
            lockCondition.await()
        } catch (_: InterruptedException) {
            // Whoever waits checks again what it was waiting for
        }
    }

    @Throws(IOException::class)
    fun flush() = multiplexer.flush()

    /** Closes it at both ends. */
    @Throws(IOException::class)
    override fun close() {
        flush()
        lock.withLock {
            if (!isOpen) return
            isOpen = false
            readBuffer.clear()
            lockCondition.signalAll()
        }
        multiplexer.closeChannel(id)
    }

    /** The other end, or the whole connection, closed it. What has already arrived can still be read. */
    fun onClosed() {
        lock.withLock {
            isOpen = false
            lockCondition.signalAll()
        }
    }

    companion object {
        // The other end can't send more than this per round trip, so a small value limits the transfer speed. This
        // is the most that fits in the 2 bytes of a READ message.
        const val BUFFER_SIZE = 65535
        private const val MIN_READ_REQUEST = BUFFER_SIZE / 2
    }
}
