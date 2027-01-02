/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import java.io.IOException
import java.net.ServerSocket
import java.net.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.extensions.closeSafe

/** Gives [onSocket] the connections of other devices, each one in a coroutine of its own. */
internal class TcpListener(
    private val scope: CoroutineScope,
    private val onSocket: (Socket) -> Unit,
) {
    @Volatile
    private var server: ServerSocket? = null

    /** The port to announce, or null if it isn't listening. */
    val port: Int?
        get() = server?.localPort

    /** Does nothing if it's already listening. */
    @Synchronized
    fun start() {
        if (server != null) return
        val newServer = try {
            openServerSocketOnFreePort(LanPorts.MIN)
        } catch (e: IOException) {
            Log.e(TAG, "Error opening tcp server", e)
            return
        }
        server = newServer
        scope.launch { listen(newServer) }
    }

    @Synchronized
    fun stop() {
        server?.closeSafe()
        server = null
    }

    private fun listen(server: ServerSocket) {
        while (!server.isClosed) {
            try {
                val socket = server.accept()
                socket.configureForLink()
                scope.launch { handle(socket) }
            } catch (e: IOException) {
                Log.e(TAG, "TcpReceive exception", e)
            }
        }
        Log.w(TAG, "Stopping TCP listener")
    }

    private fun handle(socket: Socket) {
        try {
            onSocket(socket)
        } catch (e: Exception) {
            // It comes from the network, so nothing in it may stop the app
            socket.closeSafe()
            Log.e(TAG, "Exception receiving incoming TCP connection", e)
        }
    }

    private companion object {
        const val TAG = "TcpListener"
    }
}
