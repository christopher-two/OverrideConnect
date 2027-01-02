/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.net.Socket
import java.security.cert.CertificateException
import javax.net.ssl.HandshakeCompletedEvent
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.readLineBounded
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.TlsSockets

/** Encrypts a new connection and finds out, now for sure, who is at the other end. */
internal class LanHandshake(
    private val localIdentity: LocalIdentity,
    private val tlsSockets: TlsSockets,
    private val scope: CoroutineScope,
    /** The number of the connection already in use with a device, or 0. See [ConnectionNumbers]. */
    private val currentConnectionNumber: (deviceId: String) -> Long,
    private val onSecured: (SSLSocket, Long, DeviceInfo) -> Unit,
) {
    /** Blocks until the handshake is completed. */
    @WorkerThread
    @Throws(IOException::class, CertificateException::class)
    fun start(identity: ReceivedIdentity, socket: Socket, clientMode: Boolean) {
        Log.i(TAG, "Starting SSL handshake with ${identity.deviceId} trusted:${identity.isDeviceTrusted}")
        val sslSocket =
            tlsSockets.convertToSslSocket(socket, identity.deviceId, identity.isDeviceTrusted, clientMode)
        sslSocket.addHandshakeCompletedListener { event ->
            // Some Android versions don't allow calling sslSocket.getOutputStream() from the callback
            scope.launch { complete(identity, sslSocket, event) }
        }
        sslSocket.startHandshake()
        Log.d(TAG, "Handshake done")
    }

    private fun complete(identity: ReceivedIdentity, socket: SSLSocket, event: HandshakeCompletedEvent) {
        try {
            var connectionNumber = 0L
            val securePacket = if (identity.protocolVersion >= FIRST_VERSION_WITH_SECURE_IDENTITY) {
                val sentNumber = ConnectionNumbers.generate(currentConnectionNumber(identity.deviceId))
                exchangeIdentities(socket, sentNumber).also {
                    connectionNumber = ConnectionNumbers.combine(sentNumber, it.getLong(CONNECTION_NUMBER, 0))
                }
            } else {
                identity.packet
            }
            if (!isConsistent(securePacket, identity)) {
                socket.closeSafe()
                return
            }
            val deviceInfo = DeviceInfo.fromIdentityPacketAndCert(securePacket, event.peerCertificates[0])
            Log.i(TAG, "Handshake successful with ${deviceInfo.name} secured with ${event.cipherSuite}")
            onSecured(socket, connectionNumber, deviceInfo)
        } catch (e: SerializationException) {
            Log.e(TAG, "Remote device doesn't correctly implement protocol version 8", e)
            socket.closeSafe()
        } catch (e: IOException) {
            Log.e(TAG, "Handshake failed with ${identity.deviceId}", e)
            socket.closeSafe()
        }
    }

    /** The one received without encryption can't be trusted, so each end sends its identity again. */
    @Throws(IOException::class, SerializationException::class)
    private fun exchangeIdentities(socket: SSLSocket, connectionNumber: Long): NetworkPacket {
        val myIdentity = localIdentity.info.toIdentityPacket()
        if (connectionNumber != 0L) {
            myIdentity[CONNECTION_NUMBER] = connectionNumber
        }
        val writer = socket.outputStream
        writer.write(myIdentity.serialize().toByteArray(Charsets.UTF_8))
        writer.flush()
        return NetworkPacket.unserialize(readLineBounded(socket.inputStream, MAX_IDENTITY_PACKET_SIZE))
    }

    private fun isConsistent(securePacket: NetworkPacket, announced: ReceivedIdentity): Boolean {
        if (securePacket === announced.packet) return true
        if (!DeviceInfo.isValidIdentityPacket(securePacket)) {
            Log.e(TAG, "Identity packet isn't valid")
            return false
        }
        val protocolVersion = securePacket.getInt("protocolVersion")
        if (protocolVersion != announced.protocolVersion) {
            Log.e(TAG, "Protocol version changed half-way through the handshake: ${announced.protocolVersion} -> $protocolVersion")
            return false
        }
        val deviceId = securePacket.getString("deviceId")
        if (deviceId != announced.deviceId) {
            Log.e(TAG, "Device ID changed half-way through the handshake: ${announced.deviceId} -> $deviceId")
            return false
        }
        return true
    }

    companion object {
        private const val TAG = "LanHandshake"
        private const val FIRST_VERSION_WITH_SECURE_IDENTITY = 8
        private const val CONNECTION_NUMBER = "connectionNumber"
        const val MAX_IDENTITY_PACKET_SIZE = 1024 * 512
    }
}
