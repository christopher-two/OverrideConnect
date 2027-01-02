/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import java.io.Closeable
import java.security.cert.CertificateException
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback
import org.kde.kdeconnect.core.security.TrustedDevices

/** Takes each new socket up to a link: exchanges the identities and checks that the device is welcome. */
internal class BluetoothConnectionOpener(
    private val context: Context,
    private val provider: BluetoothLinkProvider,
    private val sockets: BluetoothSockets,
    private val dispatchers: AppDispatchers,
    private val localIdentity: LocalIdentity,
    trustedDevices: TrustedDevices,
) {
    private val identity = BluetoothIdentity(localIdentity, trustedDevices)

    /** They connected to me, so I send my identity first. */
    suspend fun onSocketAccepted(socket: BluetoothSocket) = open(socket) { connection ->
        val output = connection.defaultOutputStream
        output.write(identity.createPacket().serialize().toByteArray(Charsets.UTF_8))
        output.flush()

        val deviceInfo = identity.read(connection.defaultInputStream) ?: return@open false
        provider.addLink(createLink(socket, connection, deviceInfo))
        true
    }

    /** I connected to them, so they send their identity first. */
    suspend fun onSocketConnected(socket: BluetoothSocket) = open(socket) { connection ->
        val deviceInfo = identity.read(connection.defaultInputStream) ?: return@open false
        // The first one probably won't happen, but just to be safe
        if (deviceInfo.id == localIdentity.id || provider.hasLink(deviceInfo.id)) {
            return@open false
        }
        val link = createLink(socket, connection, deviceInfo)
        // If it fails, the link closes the connection
        val onSuccess = addingOnSuccess(link, socket, connection)
        link.sendPacket(identity.createPacket(), onSuccess, sendPayloadFromSameThread = true)
        true
    }

    private fun createLink(socket: BluetoothSocket, connection: ConnectionMultiplexer, deviceInfo: DeviceInfo) =
        BluetoothLink(
            context = context,
            connection = connection,
            input = connection.defaultInputStream,
            output = connection.defaultOutputStream,
            remoteAddress = socket.remoteDevice,
            deviceInfo = deviceInfo,
            provider = provider,
            dispatchers = dispatchers,
        )

    private fun addingOnSuccess(
        link: BluetoothLink,
        socket: BluetoothSocket,
        connection: ConnectionMultiplexer,
    ) = object : SendPacketStatusCallback() {
        override fun onSuccess() {
            try {
                provider.addLink(link)
            } catch (e: CertificateException) {
                // By now [open] counts it as accepted, so it has to be closed here
                Log.e(TAG, "Link rejected, closing it", e)
                close(socket, connection)
            }
        }

        override fun onFailure(e: Throwable) {
            Log.w(TAG, "Couldn't send my identity", e)
        }
    }

    /** Closes the connection unless [exchange] returns true. */
    private suspend fun open(socket: BluetoothSocket, exchange: (ConnectionMultiplexer) -> Boolean) {
        var connection: Closeable = socket
        var isAccepted = false
        try {
            delay(SetupTime)
            val multiplexer = ConnectionMultiplexer(socket, dispatchers)
            connection = multiplexer
            isAccepted = exchange(multiplexer)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // It comes from the other device, so nothing in it may stop the app
            Log.e(TAG, "Connection lost/disconnected on ${socket.remoteDevice.address}", e)
        } finally {
            if (!isAccepted) close(socket, connection)
        }
    }

    private fun close(socket: BluetoothSocket, connection: Closeable) {
        connection.closeSafe()
        sockets.remove(socket.remoteDevice, socket) // Only if it's still this one, not the socket of another link
    }

    private companion object {
        const val TAG = "BluetoothConnection"
        val SetupTime = 500.milliseconds // Delay to let bluetooth initialize stuff correctly
    }
}
