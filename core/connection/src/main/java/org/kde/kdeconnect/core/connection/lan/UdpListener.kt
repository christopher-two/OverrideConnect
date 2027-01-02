/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.SocketException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.extensions.closeSafe

/** Gives [onPacket] the announcements of other devices, each one in a coroutine of its own. */
internal class UdpListener(
    private val scope: CoroutineScope,
    private val onPacket: (DatagramPacket) -> Unit,
) {
    private var socket: DatagramSocket? = null

    /** Does nothing if it's already listening. */
    @Synchronized
    fun start() {
        if (socket != null) return
        val newSocket = open() ?: return
        socket = newSocket
        scope.launch { listen(newSocket) }
    }

    @Synchronized
    fun stop() {
        socket?.closeSafe()
        socket = null
    }

    private fun open(): DatagramSocket? {
        var newSocket: DatagramSocket? = null
        return try {
            newSocket = DatagramSocket(null)
            newSocket.reuseAddress = true
            newSocket.broadcast = true
            newSocket.bind(InetSocketAddress(LanPorts.UDP))
            newSocket
        } catch (e: SocketException) {
            // We ignore this exception and continue without being able to receive broadcasts instead of crashing the app.
            Log.e(TAG, "Error binding udp server. We can send udp broadcasts but not receive them", e)
            newSocket?.closeSafe()
            null
        }
    }

    private fun listen(socket: DatagramSocket) {
        Log.i(TAG, "Starting UDP listener")
        while (!socket.isClosed) {
            try {
                val packet = DatagramPacket(ByteArray(MAX_PACKET_SIZE), MAX_PACKET_SIZE)
                socket.receive(packet)
                scope.launch { handle(packet) }
            } catch (e: IOException) {
                Log.e(TAG, "UdpReceive exception", e)
            }
        }
        Log.w(TAG, "Stopping UDP listener")
    }

    private fun handle(packet: DatagramPacket) {
        try {
            onPacket(packet)
        } catch (e: Exception) {
            // It comes from the network, so nothing in it may stop the app
            Log.e(TAG, "Unhandled exception receiving incoming UDP connection", e)
        }
    }

    private companion object {
        const val TAG = "UdpListener"
        const val MAX_PACKET_SIZE = 1024 * 512
    }
}
