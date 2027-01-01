/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import androidx.annotation.WorkerThread
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.protocol.PacketPayload
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.security.TlsSockets

/** Goes for the payloads that [deviceId] sends. */
internal class LanPayloadReceiver(private val tlsSockets: TlsSockets, private val deviceId: String) {

    /** Connects to the port that [np] tells, or returns null if it can't. Whoever gets the payload has to read it. */
    @WorkerThread
    fun open(np: NetworkPacket, address: InetAddress): PacketPayload? {
        var socket = Socket()
        return try {
            val port = np.payloadTransferInfo.getValue("port").jsonPrimitive.int
            socket.connect(InetSocketAddress(address, port), CONNECT_TIMEOUT_MILLIS)
            socket.enableKeepAlive()
            socket = tlsSockets.convertToSslSocket(socket, deviceId, isDeviceTrusted = true, clientMode = true)
            PacketPayload(socket, np.payloadSize)
        } catch (e: Exception) {
            // The packet is still of use without its payload, and what it says comes from the other device
            socket.closeSafe()
            Log.e(TAG, "Exception connecting to payload remote socket", e)
            null
        }
    }

    private companion object {
        const val TAG = "LanPayloadReceiver"
        const val CONNECT_TIMEOUT_MILLIS = 10 * 1000
    }
}
