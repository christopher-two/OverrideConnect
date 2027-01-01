/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.os.SystemClock
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.cert.CertificateException
import javax.net.ssl.SSLHandshakeException
import org.kde.kdeconnect.core.device.SendPacketStatusCallback
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.security.TlsSockets

/** Sends the payload of a packet to [deviceId], which has to come for it to the port that the packet tells. */
internal class LanPayloadSender(private val tlsSockets: TlsSockets, private val deviceId: String) {

    /** Waits for the device and returns once it has the whole payload. Closes [server] and the payload. */
    @WorkerThread
    @Throws(IOException::class)
    fun send(np: NetworkPacket, callback: SendPacketStatusCallback, server: ServerSocket) {
        val payload = requireNotNull(np.payload) { "The packet has no payload" }
        var socket: Socket? = null
        try {
            if (np.isCanceled) {
                return
            }
            val inputStream = payload.inputStream
                ?: throw IOException("PacketPayload for packet ${np.type} has no InputStream")

            // Wait a maximum of 10 seconds for the other end to establish a connection with our socket, close it afterwards
            server.soTimeout = ACCEPT_TIMEOUT_MILLIS
            socket = server.accept()
            socket.enableKeepAlive()
            socket = tlsSockets.convertToSslSocket(socket, deviceId, isDeviceTrusted = true, clientMode = false)

            Log.i(TAG, "Beginning to send payload for ${np.type})")
            // Doesn't need closing since closing the socket also closes its stream
            val sent = copy(inputStream, socket.outputStream, np, callback)
            Log.i(TAG, "Finished sending payload ($sent bytes written)")
        } catch (e: SocketTimeoutException) {
            Log.e(TAG, "Socket for payload in packet ${np.type} timed out. The other end didn't fetch the payload.")
            throw e
        } catch (e: CertificateException) {
            // The exception can be due to several causes. "Connection closed by peer" seems to be a common one.
            // If we could distinguish different cases we could react differently for some of them, but I haven't found how.
            throw IOException("PacketPayload SSL socket failed", e)
        } catch (e: SSLHandshakeException) {
            throw IOException("PacketPayload SSL socket failed", e)
        } finally {
            server.closeSafe()
            socket?.closeSafe()
            payload.close()
        }
    }

    @Throws(IOException::class)
    private fun copy(
        input: InputStream,
        output: OutputStream,
        np: NetworkPacket,
        callback: SendPacketStatusCallback,
    ): Long {
        val buffer = ByteArray(BUFFER_SIZE)
        val size = np.payloadSize
        var sent = 0L
        var lastProgressTime = -1L
        while (!np.isCanceled) {
            val count = input.read(buffer)
            if (count == -1) break
            sent += count
            output.write(buffer, 0, count)
            if (size > 0 && lastProgressTime + PROGRESS_INTERVAL_MILLIS < SystemClock.elapsedRealtime()) {
                callback.onPayloadProgressChanged((100 * sent / size).toInt())
                lastProgressTime = SystemClock.elapsedRealtime()
            }
        }
        output.flush()
        return sent
    }

    private companion object {
        const val TAG = "LanPayloadSender"
        const val ACCEPT_TIMEOUT_MILLIS = 10 * 1000
        const val PROGRESS_INTERVAL_MILLIS = 500
        const val BUFFER_SIZE = 256 * 1024
    }
}
