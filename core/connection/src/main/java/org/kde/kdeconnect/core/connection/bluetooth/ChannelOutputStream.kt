/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.io.IOException
import java.io.OutputStream

internal class ChannelOutputStream(private val channel: MultiplexerChannel) : OutputStream() {

    @Throws(IOException::class)
    override fun close() = channel.close()

    @Throws(IOException::class)
    override fun flush() = channel.flush()

    @Throws(IOException::class)
    override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)

    @Throws(IOException::class)
    override fun write(b: ByteArray, off: Int, len: Int) = channel.write(b, off, len)
}
