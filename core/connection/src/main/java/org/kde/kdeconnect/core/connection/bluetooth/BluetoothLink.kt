/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.connection.SendResult
import org.kde.kdeconnect.core.connection.readLineBounded
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.PacketPayload
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback

class BluetoothLink(
    context: Context,
    private val connection: ConnectionMultiplexer,
    private val input: InputStream,
    private val output: OutputStream,
    private val remoteAddress: BluetoothDevice,
    override val deviceInfo: DeviceInfo,
    private val provider: BluetoothLinkProvider,
    private val dispatchers: AppDispatchers,
) : BaseLink(context, provider) {

    override val name = "BluetoothLink"

    private val writeLock = Any()

    @Volatile
    private var isDisconnected = false

    /** Gives the receivers each packet that arrives, until the connection closes. */
    fun startListening() {
        CoroutineScope(dispatchers.connections).launch {
            try {
                val stream = BufferedInputStream(input)
                while (!isDisconnected) {
                    val message = readLineBounded(stream, MAX_PACKET_SIZE)
                    if (!isDisconnected) processMessage(message)
                }
            } catch (e: IOException) {
                Log.e(TAG, "Connection to ${remoteAddress.address} likely broken.", e)
                disconnect()
            }
        }
    }

    private fun processMessage(message: String) {
        val np = try {
            NetworkPacket.unserialize(message)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unable to parse message.", e)
            return
        }
        if (np.hasPayloadTransferInfo()) {
            openPayload(np)?.let { np.payload = it }
        }
        packetReceived(np)
    }

    private fun openPayload(np: NetworkPacket): PacketPayload? = try {
        val channelId = UUID.fromString(np.payloadTransferInfo.getValue("uuid").jsonPrimitive.content)
        PacketPayload(connection.getChannelInputStream(channelId), np.payloadSize)
    } catch (e: Exception) {
        // The packet is still of use without its payload, and what it says comes from the other device
        Log.e(TAG, "Unable to get payload", e)
        null
    }

    override fun disconnect() {
        isDisconnected = true
        connection.closeSafe()
        provider.disconnectedLink(this, remoteAddress)
    }

    /** [sendPayloadFromSameThread] is ignored, we always send from the same thread! */
    @WorkerThread
    override fun sendPacket(
        np: NetworkPacket,
        callback: SendPacketStatusCallback,
        sendPayloadFromSameThread: Boolean,
    ): SendResult {
        var packetSent = false
        return try {
            val channelId = if (np.hasPayload()) openPayloadChannel(np) else null
            writePacket(np)
            packetSent = true
            if (channelId != null) {
                sendPayload(np, channelId, callback)
            }
            np.payload?.close()
            if (!np.isCanceled) {
                callback.onSuccess()
            }
            SendResult.SENT
        } catch (e: Exception) {
            callback.onFailure(e)
            if (packetSent) {
                np.payload?.close()
                SendResult.PAYLOAD_FAILED
            } else {
                SendResult.NOT_SENT
            }
        }
    }

    @Throws(IOException::class)
    private fun openPayloadChannel(np: NetworkPacket): UUID = connection.newChannel().also { id ->
        np.payloadTransferInfo = buildJsonObject { put("uuid", JsonPrimitive(id.toString())) }
    }

    @Throws(SerializationException::class, IOException::class)
    private fun writePacket(np: NetworkPacket) {
        try {
            // Lock so packets sent from different threads don't interleave
            synchronized(writeLock) {
                np.serializeTo(output)
            }
        } catch (e: Exception) {
            disconnect() // part of the packet may have been written
            throw e
        }
    }

    @Throws(IOException::class)
    private fun sendPayload(np: NetworkPacket, channelId: UUID, callback: SendPacketStatusCallback) {
        val input = np.payload?.inputStream ?: throw IOException("Payload of packet ${np.type} has no InputStream")
        connection.getChannelOutputStream(channelId).use { output ->
            val buffer = ByteArray(PAYLOAD_BUFFER_SIZE)
            var sent = 0L
            while (!np.isCanceled) {
                val count = input.read(buffer)
                if (count == -1) break
                sent += count
                output.write(buffer, 0, count)
                if (np.payloadSize > 0) {
                    callback.onPayloadProgressChanged((100 * sent / np.payloadSize).toInt())
                }
            }
            output.flush()
        }
    }

    private companion object {
        const val TAG = "BluetoothLink"
        const val MAX_PACKET_SIZE = 32 * 1024 * 1024
        const val PAYLOAD_BUFFER_SIZE = 1024
    }
}
