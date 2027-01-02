/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import android.net.Network
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.common.extensions.closeSafe

/** Tells other devices that this one is here, so that they connect to its [tcpPort]. */
internal class LanAnnouncer(
    private val context: Context,
    private val localIdentity: LocalIdentity,
    private val scope: CoroutineScope,
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val customDeviceHosts: CustomDeviceHosts,
    private val customDeviceAddresses: CustomDeviceAddresses,
    private val tcpPort: () -> Int?,
) {
    /** Announces it to the whole network, if the user trusts it, and to the hosts added by hand. */
    fun announce(network: Network?) {
        if (!context.canUseLocalNetwork()) {
            Log.w(TAG, "Will not UDP broadcast, missing ACCESS_LOCAL_NETWORK permission")
            return
        }
        scope.launch {
            val addresses = mutableListOf<InetAddress>()
            if (networkTrustPolicy.isCurrentNetworkTrusted()) {
                addresses += InetAddress.getByName(BROADCAST_ADDRESS)
            } else {
                Log.i(TAG, "Current network isn't trusted, not broadcasting")
            }
            customDeviceAddresses.update(customDeviceHosts.getHosts())
            addresses += customDeviceAddresses.addresses
            if (addresses.isNotEmpty()) {
                announceTo(addresses, network)
            }
        }
    }

    @WorkerThread
    fun announceTo(addresses: List<InetAddress>, network: Network?) {
        val port = tcpPort()
        if (port == null) {
            Log.i(TAG, "Won't broadcast UDP packet if TCP socket is not ready yet")
            return
        }
        val identity = serializeIdentity(port) ?: return
        val socket = openSocket(network) ?: return
        for (address in addresses) {
            try {
                socket.send(DatagramPacket(identity, identity.size, address, LanPorts.UDP))
            } catch (e: IOException) {
                Log.e(TAG, "Sending udp identity packet failed. Invalid address? ($address)", e)
            }
        }
        socket.closeSafe()
    }

    // Since version 8 of the protocol the port would be enough, as the identity is exchanged again
    // after the connection is encrypted, but older devices read it from here.
    private fun serializeIdentity(port: Int): ByteArray? {
        val identity = localIdentity.info.toIdentityPacket()
        identity["tcpPort"] = port
        return try {
            identity.serialize().toByteArray(Charsets.UTF_8)
        } catch (e: SerializationException) {
            Log.e(TAG, "Failed to serialize identity packet", e)
            null
        }
    }

    private fun openSocket(network: Network?): DatagramSocket? {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket()
            network?.bind(socket)
            socket.reuseAddress = true
            socket.broadcast = true
            socket
        } catch (e: SocketException) {
            Log.e(TAG, "Failed to create DatagramSocket", e)
            socket?.closeSafe()
            null
        }
    }

    private fun Network.bind(socket: DatagramSocket) {
        try {
            bindSocket(socket)
        } catch (e: IOException) {
            Log.w(TAG, "Couldn't bind socket to the network", e)
        }
    }

    private companion object {
        const val TAG = "LanAnnouncer"
        const val BROADCAST_ADDRESS = "255.255.255.255"
    }
}
