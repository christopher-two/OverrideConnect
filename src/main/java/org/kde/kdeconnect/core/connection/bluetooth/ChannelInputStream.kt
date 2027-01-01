/*
 * SPDX-FileCopyrightText: 2019 Matthijs Tijink <matthijstijink@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.io.IOException
import java.io.InputStream

internal class ChannelInputStream(private val channel: MultiplexerChannel) : InputStream() {

    override fun available(): Int = channel.available()

    @Throws(IOException::class)
    override fun close() = channel.close()

    override fun read(): Int {
        val byte = ByteArray(1)
        return if (read(byte, 0, 1) == -1) -1 else byte[0].toInt() and 0xff
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int = channel.read(b, off, len)
}
