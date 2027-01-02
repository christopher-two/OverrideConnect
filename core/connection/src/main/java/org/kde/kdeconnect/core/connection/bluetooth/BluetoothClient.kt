/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.extensions.closeSafe

/** Connects to the devices that have the app, and gives the sockets to [onSocket]. */
internal class BluetoothClient(
    private val adapter: BluetoothAdapter,
    private val scope: CoroutineScope,
    private val sockets: BluetoothSockets,
    private val onSocket: suspend (BluetoothSocket) -> Unit,
) {
    private val attempts = mutableMapOf<BluetoothDevice, Job>()

    /** Does nothing if it's already trying to. */
    @Synchronized
    fun connectTo(device: BluetoothDevice) {
        if (attempts[device]?.isActive == true) return
        attempts[device] = scope.launch {
            val socket = open(device) ?: return@launch
            // The server might have accepted a connection from this device while we were connecting
            if (sockets.add(device, socket)) {
                Log.i(TAG, "Connected to ${device.address}")
                onSocket(socket)
            } else {
                Log.i(TAG, "Already connected to ${device.address}, dropping new connection")
                socket.closeSafe()
            }
        }
    }

    private fun open(device: BluetoothDevice): BluetoothSocket? {
        if (device in sockets) {
            Log.i(TAG, "Already connected to ${device.address}")
            return null
        }
        var socket: BluetoothSocket? = null
        return try {
            adapter.cancelDiscovery() // It would slow down the connection
            socket = device.createRfcommSocketToServiceRecord(BluetoothServiceId.uuid)
            socket.connect()
            socket
        } catch (e: IOException) {
            Log.e(TAG, "Could not connect to Override Connect service on ${device.address}", e)
            socket?.closeSafe()
            null
        } catch (e: SecurityException) {
            Log.e(TAG, "Security Exception connecting to ${device.address}", e)
            socket?.closeSafe()
            null
        }
    }

    private companion object {
        const val TAG = "BluetoothClient"
    }
}
