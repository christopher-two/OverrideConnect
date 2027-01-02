/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.net.Network
import android.util.Log
import androidx.core.content.edit
import java.security.cert.CertificateException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLinkProvider
import org.kde.kdeconnect.core.connection.ConnectionPreferences
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.security.TrustedDevices

/** Creates [BluetoothLink]s to the devices that the phone is paired with by Bluetooth, if the user turned it on. */
class BluetoothLinkProvider(
    private val context: Context,
    dispatchers: AppDispatchers,
    localIdentity: LocalIdentity,
    trustedDevices: TrustedDevices,
) : BaseLinkProvider() {

    override val name: String = "BluetoothLinkProvider"

    override val priority: Int = 10

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.connections)
    private val links = ConcurrentHashMap<String, BluetoothLink>() // By device id
    private val sockets = BluetoothSockets()
    private val connectionOpener =
        BluetoothConnectionOpener(context, this, sockets, dispatchers, localIdentity, trustedDevices)

    private var server: BluetoothServer? = null
    private var client: BluetoothClient? = null
    private var finderJob: Job? = null

    @Synchronized
    override fun onStart() {
        if (server != null) {
            return // Already started
        }
        val preferences = DefaultPreferences.get(context)
        if (!preferences.getBoolean(ConnectionPreferences.KEY_BLUETOOTH_ENABLED, false)) {
            return
        }
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null || !adapter.isEnabled) {
            return
        }
        Log.i(TAG, "onStart called")
        startClient(adapter)
        startServer(adapter)
    }

    private fun startClient(adapter: BluetoothAdapter) {
        // Kept from one start to the next, as it knows which devices it's connecting to
        val client = client
            ?: BluetoothClient(adapter, scope, sockets, connectionOpener::onSocketConnected).also { client = it }
        val finder = BluetoothDeviceFinder(context, adapter, sockets, client::connectTo)
        finderJob = scope.launch { finder.find() }
    }

    private fun startServer(adapter: BluetoothAdapter) {
        val newServer = BluetoothServer(adapter, sockets, ::disableBluetooth, connectionOpener::onSocketAccepted)
        server = newServer
        scope.launch { newServer.listen() }
    }

    private fun disableBluetooth() {
        DefaultPreferences.get(context).edit { putBoolean(ConnectionPreferences.KEY_BLUETOOTH_ENABLED, false) }
    }

    @Synchronized
    override fun onNetworkChange(network: Network?) {
        Log.i(TAG, "onNetworkChange called")
        onStop()
        onStart()
    }

    @Synchronized
    override fun onStop() {
        finderJob?.cancel()
        finderJob = null
        server?.stop()
        server = null
    }

    internal fun hasLink(deviceId: String): Boolean = links.containsKey(deviceId)

    /**
     * @throws CertificateException if the link was rejected because its certificate is not the one of the device.
     * The caller has to close its connection.
     */
    @Throws(CertificateException::class)
    internal fun addLink(link: BluetoothLink) {
        Log.i(TAG, "addLink to ${link.deviceId}")
        val oldLink: BluetoothLink?
        synchronized(links) {
            oldLink = links[link.deviceId]
            if (oldLink != null && oldLink.deviceInfo.certificate != link.deviceInfo.certificate) {
                throw CertificateException("The certificate of the new link to ${link.deviceId} doesn't match")
            }
            links[link.deviceId] = link
        }
        try {
            onConnectionReceived(link)
        } catch (e: CertificateException) {
            links.remove(link.deviceId, link) // It wasn't added to the device
            throw e
        }
        link.startListening()
        if (oldLink != null) {
            Log.i(TAG, "Removing old connection to same device")
            oldLink.disconnect()
        }
    }

    fun disconnectedLink(link: BluetoothLink, remoteAddress: BluetoothDevice) {
        Log.i(TAG, "disconnectedLink called")
        sockets.remove(remoteAddress)
        links.remove(link.deviceId, link) // Do not let an old link remove its replacement
        onConnectionLost(link)
    }

    private companion object {
        const val TAG = "BluetoothLinkProvider"
    }
}
