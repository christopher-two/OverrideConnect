/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.protocol

import org.kde.kdeconnect.core.common.extensions.closeSafe
import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.InputStream
import java.net.Socket

class PacketPayload : Closeable {
    /**
     * **NOTE: Do not close the InputStream directly call PacketPayload.close() instead, this is because of this [bug](https://issuetracker.google.com/issues/37018094)**
     */
    val inputStream: InputStream?
    private val inputSocket: Socket?
    val payloadSize: Long

    constructor(payloadSize: Long) : this(null, payloadSize)

    constructor(data: ByteArray) : this(ByteArrayInputStream(data), data.size.toLong())

    /**
     * **NOTE: Do not use this to set an SSLSockets InputStream as the payload, use PacketPayload(Socket, long) instead because of this [bug](https://issuetracker.google.com/issues/37018094)**
     */
    constructor(inputStream: InputStream?, payloadSize: Long) {
        this.inputSocket = null
        this.inputStream = inputStream
        this.payloadSize = payloadSize
    }

    constructor(inputSocket: Socket, payloadSize: Long) {
        this.inputSocket = inputSocket
        this.inputStream = inputSocket.getInputStream()
        this.payloadSize = payloadSize
    }

    override fun close() {
        inputStream?.closeSafe()
        inputSocket?.closeSafe()
    }
}
