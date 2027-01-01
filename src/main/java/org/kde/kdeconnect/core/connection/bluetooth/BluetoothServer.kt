/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import org.kde.kdeconnect.core.common.extensions.closeSafe

/** Gives [onSocket] the connections of other devices, one by one. It can't be started again after stopping it. */
internal class BluetoothServer(
    private val adapter: BluetoothAdapter,
    private val sockets: BluetoothSockets,
    private val onPermissionDenied: () -> Unit,
    private val onSocket: suspend (BluetoothSocket) -> Unit,
) {
    private var isStopped = false
    private var serverSocket: BluetoothServerSocket? = null

    suspend fun listen() {
        val server = open() ?: return
        try {
            while (true) {
                val socket = server.accept()
                if (sockets.add(socket.remoteDevice, socket)) {
                    Log.i(TAG, "Received connection from ${socket.remoteDevice.address}")
                    onSocket(socket)
                } else {
                    Log.i(TAG, "Received duplicate connection from ${socket.remoteDevice.address}")
                    socket.closeSafe()
                }
            }
        } catch (e: IOException) {
            Log.d(TAG, "Bluetooth Server stopped", e) // Also when it's closed on purpose
        } catch (e: SecurityException) {
            Log.e(TAG, "Without permission to accept connections", e)
        } finally {
            server.closeSafe()
        }
    }

    @Synchronized
    fun stop() {
        isStopped = true
        serverSocket?.closeSafe()
    }

    private fun open(): BluetoothServerSocket? {
        val newSocket = try {
            adapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, BluetoothServiceId.uuid)
        } catch (e: IOException) {
            Log.e(TAG, "Couldn't listen", e)
            return null
        } catch (e: SecurityException) {
            Log.e(TAG, "Security Exception for CONNECT", e)
            onPermissionDenied()
            return null
        }
        return synchronized(this) {
            if (isStopped) {
                newSocket.closeSafe()
                null
            } else {
                serverSocket = newSocket
                newSocket
            }
        }
    }

    private companion object {
        const val TAG = "BluetoothServer"
        const val SERVICE_NAME = "Override Connect"
    }
}
