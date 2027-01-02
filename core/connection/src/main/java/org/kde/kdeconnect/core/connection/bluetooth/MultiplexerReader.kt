/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.kde.kdeconnect.core.connection.bluetooth.MultiplexerChannel.Companion.BUFFER_SIZE

/** Reads the messages of the other end and tells the [multiplexer] what each one asks for. */
internal class MultiplexerReader(
    private val input: InputStream,
    private val multiplexer: ConnectionMultiplexer,
) {
    private var hasReceivedProtocolVersion = false

    @Throws(IOException::class)
    fun readMessage() {
        val header = MessageHeader.parse(readBytes(MessageHeader.SIZE))
        if (!hasReceivedProtocolVersion && header.type != MessageHeader.PROTOCOL_VERSION) {
            throw IOException("Did not receive protocol version message! Received a message of type ${header.type}")
        }
        when (header.type) {
            MessageHeader.OPEN_CHANNEL -> multiplexer.onChannelOpened(header.channelId)
            MessageHeader.CLOSE_CHANNEL -> multiplexer.onChannelClosed(header.channelId)
            MessageHeader.READ -> multiplexer.onReadRequested(header.channelId, readRequestedAmount(header))
            MessageHeader.WRITE -> multiplexer.onDataReceived(header.channelId, readData(header))
            MessageHeader.PROTOCOL_VERSION -> checkProtocolVersion(header)
            else -> throw IOException("Invalid message type ${header.type}")
        }
    }

    @Throws(IOException::class)
    private fun readRequestedAmount(header: MessageHeader): Int {
        if (header.contentLength != 2) {
            throw IOException("Message length is invalid for 'MESSAGE_READ'!")
        }
        return readContent(header).getUnsignedShort()
    }

    @Throws(IOException::class)
    private fun readData(header: MessageHeader): ByteArray {
        if (header.contentLength > BUFFER_SIZE) {
            throw IOException("Message length is bigger than read size!")
        }
        return readBytes(header.contentLength)
    }

    @Throws(IOException::class)
    private fun checkProtocolVersion(header: MessageHeader) {
        // Allow more than 4 bytes data, for future extensibility
        if (header.contentLength < 4) {
            throw IOException("Message length is invalid for 'MESSAGE_PROTOCOL_VERSION'!")
        }
        val content = readContent(header)
        val minimumVersion = content.getUnsignedShort()
        val maximumVersion = content.getUnsignedShort()
        if (ConnectionMultiplexer.PROTOCOL_VERSION !in minimumVersion..maximumVersion) {
            throw IOException("Unsupported protocol version $minimumVersion - $maximumVersion!")
        }
        hasReceivedProtocolVersion = true // We now support receiving other messages
    }

    private fun readContent(header: MessageHeader): ByteBuffer =
        ByteBuffer.wrap(readBytes(header.contentLength)).order(ByteOrder.BIG_ENDIAN)

    @Throws(IOException::class)
    private fun readBytes(size: Int): ByteArray {
        val bytes = ByteArray(size)
        var count = 0
        while (count < size) {
            val read = input.read(bytes, count, size - count)
            if (read == -1) {
                throw IOException("Couldn't read enough bytes!")
            }
            count += read
        }
        return bytes
    }
}
