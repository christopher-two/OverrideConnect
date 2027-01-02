/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

/** What goes before the content of each message of the multiplexer: its type, its length and its channel. */
internal class MessageHeader(val type: Byte, val channelId: UUID, val contentLength: Int) {

    /** The whole message, with the header written and the position where the content goes. */
    fun toBuffer(): ByteBuffer = ByteBuffer.allocate(SIZE + contentLength).order(ByteOrder.BIG_ENDIAN).apply {
        put(type)
        putShort(contentLength.toShort()) // Unsigned for the other end
        putLong(channelId.mostSignificantBits)
        putLong(channelId.leastSignificantBits)
    }

    companion object {
        const val SIZE = 19

        const val PROTOCOL_VERSION: Byte = 0 // Negotiate the protocol version
        const val OPEN_CHANNEL: Byte = 1 // Open a new channel
        const val CLOSE_CHANNEL: Byte = 2 // Close a channel
        const val READ: Byte = 3 // Request some bytes from a channel
        const val WRITE: Byte = 4 // Write some bytes to a channel

        /** [bytes] has to hold at least the [SIZE] of a header. */
        fun parse(bytes: ByteArray): MessageHeader {
            val buffer = ByteBuffer.wrap(bytes, 0, SIZE).order(ByteOrder.BIG_ENDIAN)
            val type = buffer.get()
            val contentLength = buffer.getUnsignedShort()
            return MessageHeader(type, UUID(buffer.getLong(), buffer.getLong()), contentLength)
        }
    }
}

internal fun ByteBuffer.getUnsignedShort(): Int = getShort().toInt() and 0xffff
