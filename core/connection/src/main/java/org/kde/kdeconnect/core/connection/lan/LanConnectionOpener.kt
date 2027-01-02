/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.net.DatagramPacket
import java.net.InetAddress
import java.net.Socket
import java.security.cert.CertificateException
import javax.net.SocketFactory
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.isPrivateAddress
import org.kde.kdeconnect.core.connection.readLineBounded
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.security.TrustedDevices

/** Takes the devices that reach this one, by either way, up to the encrypted [handshake]. */
internal class LanConnectionOpener(
    private val localIdentity: LocalIdentity,
    private val trustedDevices: TrustedDevices,
    private val identityReader: IdentityReader,
    private val customDeviceAddresses: CustomDeviceAddresses,
    private val handshake: LanHandshake,
    private val tcpAttempts: ConnectionRateLimiter<InetAddress> = ConnectionRateLimiter(),
    private val udpAttempts: ConnectionRateLimiter<InetAddress> = ConnectionRateLimiter(),
    private val deviceAttempts: ConnectionRateLimiter<String> = ConnectionRateLimiter(),
    private val connectedDeviceCount: () -> Int,
) {
    /** They received my announcement and connect to me. The first thing they send should be their identity. */
    @WorkerThread
    @Throws(IOException::class, CertificateException::class)
    fun onSocketAccepted(socket: Socket) {
        val address = socket.inetAddress
        val identity = if (accepts(address, tcpAttempts)) readIdentity(socket) else null
        if (identity == null || isDuplicate(identity, address) || !isForMe(identity)) {
            socket.closeSafe()
            return
        }
        Log.i(TAG, "identity packet received from a TCP connection from ${identity.deviceName}")
        secure(identity, socket, clientMode = true) // Whoever is the TCP server is the SSL client
    }

    /** I received their announcement, so I connect to them and send my identity. */
    @WorkerThread
    fun onAnnouncementReceived(packet: DatagramPacket) {
        val address = packet.address
        // If they are already connecting to us, we don't need to connect to them
        if (tcpAttempts.isRecent(address) || !accepts(address, udpAttempts)) return
        val identity = identityReader.read(String(packet.data, 0, packet.length, Charsets.UTF_8)) ?: return
        if (deviceAttempts.isTooSoon(identity.deviceId)) {
            Log.i(TAG, "Discarding second packet from the same device ${identity.deviceId} received too quickly")
            return
        }
        Log.i(TAG, "Broadcast identity packet received from ${identity.deviceName}")

        val tcpPort = identity.packet.getInt("tcpPort", LanPorts.MIN)
        if (tcpPort !in LanPorts.MIN..LanPorts.MAX) {
            Log.e(TAG, "TCP port outside of kdeconnect's range")
            return
        }

        var socket: Socket? = null
        try {
            socket = SocketFactory.getDefault().createSocket(address, tcpPort)
            socket.configureForLink()
            sendIdentity(socket, identity)
            secure(identity, socket, clientMode = false)
            socket = null // The SSL socket now owns the underlying socket, or it was rejected and closed.
        } catch (e: Exception) {
            Log.e(TAG, "Exception receiving incoming UDP connection", e)
        } finally {
            socket?.closeSafe()
        }
    }

    private fun isDuplicate(identity: ReceivedIdentity, address: InetAddress): Boolean {
        // Always counted, so that we don't connect to them if their announcement also arrives from another address
        val isSameDeviceTooSoon = deviceAttempts.isTooSoon(identity.deviceId)
        // We might be connecting to them already, and only the tie-break can handle two connections at once
        val isDuplicate = !identity.supportsTieBreak && (udpAttempts.isRecent(address) || isSameDeviceTooSoon)
        if (isDuplicate) {
            Log.i(TAG, "Discarding second connection from the same device ${identity.deviceId} received too quickly")
        }
        return isDuplicate
    }

    private fun accepts(address: InetAddress, attempts: ConnectionRateLimiter<InetAddress>): Boolean {
        if (attempts.isTooSoon(address)) {
            Log.i(TAG, "Discarding second packet from the same ip $address received too quickly")
            return false
        }
        if (!isPrivateAddress(address) && address !in customDeviceAddresses) {
            Log.i(TAG, "Discarding packet from a non-local IP: $address")
            return false
        }
        return true
    }

    private fun readIdentity(socket: Socket): ReceivedIdentity? {
        val message = try {
            // We don't use a BufferedInputStream on purpose, since BufferedReader reads ahead and would require
            // us to keep a single BufferedInputStream instance and pass it around to make sure we don't lose data.
            // This means we are readying byte by byte directly from the OS, which is slow, but only for the handshake.
            readLineBounded(socket.getInputStream(), LanHandshake.MAX_IDENTITY_PACKET_SIZE)
        } catch (e: IOException) {
            Log.e(TAG, "Exception while receiving TCP packet", e)
            return null
        }
        return identityReader.read(message)
    }

    private fun isForMe(identity: ReceivedIdentity): Boolean {
        val targetDeviceId = identity.packet.getStringOrNull("targetDeviceId")
        if (targetDeviceId != null && targetDeviceId != localIdentity.id) {
            Log.e(TAG, "Received a connection request for a device that isn't me: $targetDeviceId")
            return false
        }
        val targetProtocolVersion = identity.packet.getIntOrNull("targetProtocolVersion")
        if (targetProtocolVersion != null && targetProtocolVersion != DeviceInfo.PROTOCOL_VERSION) {
            Log.e(TAG, "Received a connection request for a protocol version that isn't mine: $targetProtocolVersion")
            return false
        }
        return true
    }

    @Throws(IOException::class)
    private fun sendIdentity(socket: Socket, recipient: ReceivedIdentity) {
        val myIdentity = localIdentity.info.toIdentityPacket()
        myIdentity["targetDeviceId"] = recipient.deviceId
        myIdentity["targetProtocolVersion"] = recipient.packet.getString("protocolVersion")
        myIdentity[ReceivedIdentity.SUPPORTS_TIE_BREAK] = true
        val out = socket.getOutputStream()
        out.write(myIdentity.serialize().toByteArray())
        out.flush()
    }

    /** Blocks until the handshake is completed, or closes the socket if the device isn't welcome. */
    @WorkerThread
    @Throws(IOException::class, CertificateException::class)
    private fun secure(identity: ReceivedIdentity, socket: Socket, clientMode: Boolean) {
        if (!canConnect(identity)) {
            socket.closeSafe()
            return
        }
        handshake.start(identity, socket, clientMode)
    }

    private fun canConnect(identity: ReceivedIdentity): Boolean {
        val deviceId = identity.deviceId
        if (!identity.isDeviceTrusted) {
            val hasRoom = connectedDeviceCount() < MAX_UNPAIRED_CONNECTIONS
            if (!hasRoom) Log.w(TAG, "Too many devices on the network. Ignoring $deviceId")
            return hasRoom
        }
        if (trustedDevices.getProtocolVersion(deviceId) > identity.protocolVersion) {
            Log.w(TAG, "Refusing to connect to a device using an older protocol version:${identity.protocolVersion}")
            return false
        }
        if (!trustedDevices.hasCertificate(deviceId)) {
            Log.e(TAG, "Device trusted but no cert stored. This should not happen.")
            return false
        }
        return true
    }

    private companion object {
        const val TAG = "LanConnectionOpener"
        const val MAX_UNPAIRED_CONNECTIONS = 42
    }
}
