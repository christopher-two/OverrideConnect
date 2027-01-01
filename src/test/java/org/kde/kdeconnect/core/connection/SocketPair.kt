/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import java.io.Closeable
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

/** Two connected sockets of this machine, one for each end of a link. */
class SocketPair : Closeable {
    val near: Socket
    val far: Socket

    init {
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { server ->
            near = Socket(server.inetAddress, server.localPort)
            far = server.accept()
        }
        far.soTimeout = 10_000
    }

    override fun close() {
        near.close()
        far.close()
    }
}
