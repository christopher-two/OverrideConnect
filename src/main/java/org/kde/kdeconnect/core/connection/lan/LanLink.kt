/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import javax.net.ssl.SSLSocket
import kotlin.concurrent.Volatile
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.BaseLinkProvider
import org.kde.kdeconnect.core.device.DeviceInfo
import org.kde.kdeconnect.core.device.SendPacketStatusCallback
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.connection.LineTooLongException
import org.kde.kdeconnect.core.device.TrustedDevices
import org.kde.kdeconnect.core.connection.readLineBounded
import org.kde.kdeconnect.core.security.TlsSockets

class LanLink(
    context: Context,
    linkProvider: BaseLinkProvider,
    override var deviceInfo: DeviceInfo,
    @Volatile private var socket: SSLSocket,
    dispatchers: AppDispatchers,
    private val trustedDevices: TrustedDevices,
    tlsSockets: TlsSockets,
) : BaseLink(context, linkProvider) {

    override val name = "LanLink"

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.connections)
    private val payloadSender = LanPayloadSender(tlsSockets, deviceInfo.id)
    private val payloadReceiver = LanPayloadReceiver(tlsSockets, deviceInfo.id)
    private val writeLock = Any()

    override fun disconnect() {
        Log.i(TAG, "Disconnect socket: ${socket.hashCode()}")
        try {
            socket.close()
        } catch (e: IOException) {
            Log.e(TAG, "Disconnect error", e)
        }
    }

    fun reset(newSocket: SSLSocket, newDeviceInfo: DeviceInfo) {
        deviceInfo = newDeviceInfo
        val oldSocket = socket
        socket = newSocket
        oldSocket.closeSafe() // Whoever reads from it stops
        startListening()
    }

    /** Gives the receivers each packet that arrives, until the socket closes. */
    fun startListening() {
        val currentSocket = socket
        scope.launch {
            try {
                val stream = BufferedInputStream(currentSocket.inputStream)
                while (true) {
                    readPacket(stream)?.let(::onPacketRead)
                }
            } catch (e: Exception) {
                // Also if the packet isn't valid, as there's no way to know where the next one starts
                Log.i(TAG, "Socket closed: ${currentSocket.hashCode()}. Reason: ${e.message}")
                currentSocket.closeSafe()
            }
            onSocketClosed(currentSocket)
        }
    }

    /** The next packet, or null if none has arrived in a while or it was too long. */
    @Throws(IOException::class)
    private fun readPacket(stream: InputStream): NetworkPacket? {
        val isTrusted = trustedDevices.isTrusted(deviceId)
        val maxSize = if (isTrusted) MAX_PACKET_SIZE else MAX_UNPAIRED_PACKET_SIZE
        val line = try {
            readLineBounded(stream, maxSize)
        } catch (e: LineTooLongException) {
            if (!isTrusted) throw e
            return null
        } catch (_: SocketTimeoutException) {
            return null
        }
        return NetworkPacket.unserialize(line)
    }

    private fun onPacketRead(np: NetworkPacket) {
        if (np.hasPayloadTransferInfo()) {
            val address = (socket.remoteSocketAddress as InetSocketAddress).address
            payloadReceiver.open(np, address)?.let { np.payload = it }
        }
        packetReceived(np)
    }

    private suspend fun onSocketClosed(closedSocket: SSLSocket) {
        delay(ReplacementWait) // We might receive a new socket meanwhile
        if (closedSocket === socket) {
            Log.i(TAG, "Socket closed and there's no new socket, disconnecting device")
            linkProvider.onConnectionLost(this)
        }
    }

    @WorkerThread
    override fun sendPacket(
        np: NetworkPacket,
        callback: SendPacketStatusCallback,
        sendPayloadFromSameThread: Boolean
    ): Boolean {
        var payloadTransferStarted = false
        try {
            val payloadServer = if (np.hasPayload()) openPayloadServer(np) else null
            writePacket(np, payloadServer)
            if (payloadServer != null) {
                payloadTransferStarted = true // From here on, whoever sends the payload closes it
                if (sendPayloadFromSameThread) {
                    payloadSender.send(np, callback, payloadServer)
                } else {
                    scope.launch { sendPayloadAsync(np, callback, payloadServer) }
                }
            }
            if (!np.isCanceled) {
                callback.onSuccess()
            }
            return true
        } catch (e: Exception) {
            callback.onFailure(e)
            return false
        } finally {
            if (!payloadTransferStarted) {
                np.payload?.close()
            }
        }
    }

    @Throws(IOException::class)
    private fun openPayloadServer(np: NetworkPacket): ServerSocket =
        openServerSocketOnFreePort(LanPorts.PAYLOAD_MIN).also { server ->
            np.payloadTransferInfo = buildJsonObject { put("port", JsonPrimitive(server.localPort)) }
        }

    private fun writePacket(np: NetworkPacket, payloadServer: ServerSocket?) {
        try {
            // Lock so packets sent from different threads don't interleave
            synchronized(writeLock) {
                np.serializeTo(socket.outputStream)
            }
        } catch (e: Exception) {
            disconnect() // main socket is broken, disconnect
            payloadServer?.closeSafe()
            throw e
        }
    }

    private fun sendPayloadAsync(np: NetworkPacket, callback: SendPacketStatusCallback, server: ServerSocket) {
        try {
            payloadSender.send(np, callback, server)
        } catch (e: IOException) {
            Log.e(TAG, "Async sendPayload failed for packet of type ${np.type}. The Plugin was NOT notified.", e)
        }
    }

    private companion object {
        const val TAG = "LanLink"
        const val MAX_PACKET_SIZE: Int = 32 * 1024 * 1024
        const val MAX_UNPAIRED_PACKET_SIZE: Int = 64 * 1024
        val ReplacementWait = 300.milliseconds
    }
}
