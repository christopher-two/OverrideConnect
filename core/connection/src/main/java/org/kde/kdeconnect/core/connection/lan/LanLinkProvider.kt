/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import android.net.Network
import android.util.Log
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import java.security.cert.CertificateException
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.SSLSocket
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.BaseLinkProvider
import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.common.extensions.closeSafe
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.security.TlsSockets
import org.kde.kdeconnect.core.security.TrustedDevices

/**
 * This LanLinkProvider creates [LanLink]s to other devices on the same network.
 */
class LanLinkProvider(
    private val context: Context,
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val customDeviceHosts: CustomDeviceHosts,
    private val dispatchers: AppDispatchers,
    private val localIdentity: LocalIdentity,
    private val trustedDevices: TrustedDevices,
    private val tlsSockets: TlsSockets,
) : BaseLinkProvider() {

    override val name: String = "LanLinkProvider"

    override val priority: Int = 20

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.connections)
    private val links = ConcurrentHashMap<String, LanLink>() // By device id

    private val customDeviceAddresses = CustomDeviceAddresses()
    private val connectionOpener = LanConnectionOpener(
        localIdentity = localIdentity,
        trustedDevices = trustedDevices,
        identityReader = IdentityReader(localIdentity, trustedDevices, networkTrustPolicy),
        customDeviceAddresses = customDeviceAddresses,
        handshake = LanHandshake(localIdentity, tlsSockets, scope, ::connectionNumberOf, ::addOrUpdateLink),
        connectedDeviceCount = links::size,
    )
    private val udpListener = UdpListener(scope, connectionOpener::onAnnouncementReceived)
    private val tcpListener = TcpListener(scope, connectionOpener::onSocketAccepted)
    private val announcer = LanAnnouncer(
        context = context,
        localIdentity = localIdentity,
        scope = scope,
        networkTrustPolicy = networkTrustPolicy,
        customDeviceHosts = customDeviceHosts,
        customDeviceAddresses = customDeviceAddresses,
        tcpPort = tcpListener::port,
    )
    private val mdnsDiscovery = MdnsDiscovery(
        context = context,
        localIdentity = localIdentity,
        networkTrustPolicy = networkTrustPolicy,
        dispatchers = dispatchers,
        tcpPort = tcpListener::port,
        isConnected = links::containsKey,
        onDeviceFound = { address, network -> announcer.announceTo(listOf(address), network) },
    )

    private var customDeviceHostsJob: Job? = null
    private var networkChangeJob: Job? = null

    @Volatile
    private var isStopped = true

    override fun onStart() {
        isStopped = false

        customDeviceHostsJob?.cancel()
        customDeviceHostsJob = scope.launch {
            customDeviceHosts.observeHosts().collect(customDeviceAddresses::update)
        }

        udpListener.start()
        tcpListener.start()

        synchronized(mdnsDiscovery) {
            mdnsDiscovery.startDiscovering()
            if (networkTrustPolicy.isCurrentNetworkTrusted()) {
                mdnsDiscovery.startAnnouncing()
            }
        }

        announcer.announce(null)
    }

    override fun onStop() {
        isStopped = true
        customDeviceHostsJob?.cancel()
        synchronized(mdnsDiscovery) {
            mdnsDiscovery.stopAnnouncing()
            mdnsDiscovery.stopDiscovering()
        }
        tcpListener.stop()
        udpListener.stop()
    }

    @Synchronized
    override fun onNetworkChange(network: Network?) {
        // Stop announcing right away, or we could announce ourselves on an untrusted network
        if (!networkTrustPolicy.isCurrentNetworkTrusted()) {
            synchronized(mdnsDiscovery) {
                mdnsDiscovery.stopAnnouncing() // noop if already stopped
            }
        }
        if (network != null) {
            handleNetworkChange(network)
        } else {
            // Debounce refreshes without a target network
            networkChangeJob?.cancel()
            networkChangeJob = scope.launch {
                delay(NetworkChangeDebounce)
                handleNetworkChange(null)
            }
        }
    }

    private fun handleNetworkChange(network: Network?) {
        if (isStopped) return
        udpListener.start()
        tcpListener.start()

        announcer.announce(network)
        synchronized(mdnsDiscovery) {
            if (networkTrustPolicy.isCurrentNetworkTrusted()) {
                mdnsDiscovery.startAnnouncing() // noop if already announcing
            } else {
                mdnsDiscovery.stopAnnouncing() // noop if already stopped
            }
            mdnsDiscovery.stopDiscovering()
            mdnsDiscovery.startDiscovering()
        }
    }

    override fun onConnectionLost(link: BaseLink) {
        // Do not let an old connection remove its replacement.
        if (links.remove(link.deviceId, link)) {
            super.onConnectionLost(link)
        }
    }

    private fun connectionNumberOf(deviceId: String): Long = links[deviceId]?.connectionNumber ?: 0

    /** Uses [socket] from now on to send packets to the device and receive them, with a new link if it had none. */
    @VisibleForTesting
    @WorkerThread
    @Synchronized
    internal fun addOrUpdateLink(socket: SSLSocket, connectionNumber: Long, deviceInfo: DeviceInfo) {
        val existingLink = links[deviceInfo.id]
        if (existingLink == null) {
            Log.d(TAG, "Creating a new link for device ${deviceInfo.id}")
            val link = LanLink(
                context, this, deviceInfo, socket, dispatchers, trustedDevices, tlsSockets, connectionNumber,
            )
            links[deviceInfo.id] = link
            try {
                onConnectionReceived(link)
            } catch (e: CertificateException) {
                Log.e(TAG, "Link rejected, closing it", e)
                links.remove(deviceInfo.id, link) // It wasn't added to the device
                socket.closeSafe()
                return
            }
            link.startListening()
            return
        }
        if (existingLink.deviceInfo.certificate != deviceInfo.certificate) {
            Log.e(TAG, "LanLink was asked to replace a socket but the certificate doesn't match, aborting")
            socket.closeSafe()
            return
        }
        if (existingLink.shouldKeepCurrentConnection(connectionNumber)) {
            Log.i(TAG, "Both devices connected at once, keeping the current connection to ${deviceInfo.id}")
            socket.closeSafe()
            return
        }
        Log.d(TAG, "Reusing same link for device ${deviceInfo.id}")
        existingLink.reset(socket, connectionNumber, deviceInfo)
        onDeviceInfoUpdated(deviceInfo)
    }

    private companion object {
        const val TAG = "LanLinkProvider"
        val NetworkChangeDebounce = 200.milliseconds
    }
}
