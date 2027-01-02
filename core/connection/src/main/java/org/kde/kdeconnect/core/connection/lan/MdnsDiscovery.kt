/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import android.net.Network
import android.net.nsd.NsdManager
import android.net.nsd.NsdManager.DiscoveryListener
import android.net.nsd.NsdManager.RegistrationListener
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.net.wifi.WifiManager.MulticastLock
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService
import java.net.InetAddress
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.protocol.DeviceInfo

/** Finds other devices by mDNS, for the networks that drop broadcasts, and lets them find this one. */
internal class MdnsDiscovery(
    private val context: Context,
    private val localIdentity: LocalIdentity,
    private val networkTrustPolicy: NetworkTrustPolicy,
    dispatchers: AppDispatchers,
    private val tcpPort: () -> Int?,
    private val isConnected: (deviceId: String) -> Boolean,
    private val onDeviceFound: (InetAddress, Network?) -> Unit,
) {
    private val nsdManager: NsdManager = context.getSystemService<NsdManager>()!!
    private val multicastLock: MulticastLock =
        context.getSystemService<WifiManager>()!!.createMulticastLock("kdeConnectMdnsMulticastLock")
    private val resolveQueue = NsdResolveQueue(nsdManager)
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.main)

    private var registrationListener: RegistrationListener? = null
    private var discoveryListener: DiscoveryListener? = null
    private var timeoutJob: Job? = null

    @Synchronized
    fun startDiscovering() {
        if (!context.canUseLocalNetwork()) {
            Log.w(TAG, "Will not MDNS discover, missing ACCESS_LOCAL_NETWORK permission")
            return
        }
        if (!networkTrustPolicy.isCurrentNetworkTrusted()) {
            Log.i(TAG, "Will not MDNS discover on an untrusted network")
            return
        }
        if (discoveryListener != null) return

        val listener = createDiscoveryListener()
        multicastLock.acquire()
        discoveryListener = listener
        // Schedule before requesting discovery so even an immediate failure callback
        // can cancel the timeout belonging to this discovery session.
        timeoutJob = scope.launch { stopAfterTimeout(listener) }
        try {
            nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (e: SecurityException) {
            Log.w(TAG, "Couldn't start MDNS discovery: ${e.message}")
            clearDiscovery(listener)
        } catch (e: RuntimeException) {
            clearDiscovery(listener)
            throw e
        }
    }

    private suspend fun stopAfterTimeout(listener: DiscoveryListener) {
        delay(DiscoveryTimeout)
        synchronized(this) {
            if (discoveryListener === listener) {
                Log.d(TAG, "Mdns discovery window timed out, stopping discovery to release MulticastLock")
                stopDiscovering()
            }
        }
    }

    @Synchronized
    fun stopDiscovering() {
        val listener = discoveryListener ?: return
        try {
            nsdManager.stopServiceDiscovery(listener)
        } catch (_: IllegalArgumentException) {
            // Ignore "listener not registered" exception
        } finally {
            clearDiscovery(listener)
        }
    }

    // Ends the current discovery session, but only if `listener` belongs to it:
    // callbacks from an already-stopped session can arrive late and must not
    // clear a newer session.
    @Synchronized
    private fun clearDiscovery(listener: DiscoveryListener) {
        if (discoveryListener !== listener) return
        timeoutJob?.cancel()
        timeoutJob = null
        discoveryListener = null
        if (multicastLock.isHeld) {
            multicastLock.release()
        }
    }

    @Synchronized
    fun startAnnouncing() {
        if (!context.canUseLocalNetwork()) {
            Log.w(TAG, "Will not MDNS announce, missing ACCESS_LOCAL_NETWORK permission")
            return
        }
        if (registrationListener != null) return
        val port = tcpPort()
        if (port == null) {
            Log.w(TAG, "Couldn't start announcing via MDNS: there is no port to announce")
            return
        }
        val listener = createRegistrationListener()
        try {
            nsdManager.registerService(createServiceInfo(port), NsdManager.PROTOCOL_DNS_SD, listener)
            registrationListener = listener
        } catch (e: SecurityException) {
            Log.w(TAG, "Couldn't start announcing via MDNS: ${e.message}")
        }
    }

    @Synchronized
    fun stopAnnouncing() {
        val listener = registrationListener ?: return
        try {
            nsdManager.unregisterService(listener)
        } catch (_: IllegalArgumentException) {
            // Ignore "listener not registered" exception
        }
        registrationListener = null
    }

    private fun createServiceInfo(tcpPort: Int) = NsdServiceInfo().apply {
        val deviceId = localIdentity.id
        // Without resolving the DNS, the service name is the only info we have so it must be sufficient to identify a device.
        // Also, it must be unique, otherwise it will be automatically renamed. For these reasons we use the deviceId.
        serviceName = deviceId
        serviceType = SERVICE_TYPE
        port = tcpPort

        // The following fields aren't really used for anything, since we can't include enough info
        // for it to be useful (namely: we can't include the device certificate).
        // Each field (key + value) needs to be < 255 bytes. All the fields combined need to be < 1300 bytes.
        setAttribute("id", deviceId)
        setAttribute("name", localIdentity.name)
        setAttribute("type", localIdentity.type.toString())
        setAttribute("protocol", DeviceInfo.PROTOCOL_VERSION.toString())
    }

    private fun createRegistrationListener() = object : RegistrationListener {
        override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {
            // If Android changed the service name to avoid conflicts, here we can read it.
            Log.i(TAG, "Registered ${serviceInfo.serviceName}")
        }

        override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
            Log.e(TAG, "Registration failed with: $errorCode")
            synchronized(this@MdnsDiscovery) {
                if (registrationListener === this) {
                    registrationListener = null
                }
            }
        }

        override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) {
            Log.d(TAG, "Service unregistered: $serviceInfo")
        }

        override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
            Log.e(TAG, "Unregister of $serviceInfo failed with: $errorCode")
        }
    }

    private fun createDiscoveryListener() = object : DiscoveryListener {
        private val myId: String = localIdentity.id

        override fun onDiscoveryStarted(serviceType: String?) {
            Log.i(TAG, "Service discovery started: $serviceType")
        }

        override fun onServiceFound(serviceInfo: NsdServiceInfo) {
            Log.d(TAG, "Service discovered: $serviceInfo")
            val deviceId = serviceInfo.serviceName
            when {
                deviceId == myId -> Log.d(TAG, "Discovered myself, ignoring.")

                isConnected(deviceId) ->
                    Log.i(TAG, "MDNS discovered $deviceId to which I'm already connected to. Ignoring.")

                // We use a queue because only one service can be resolved at
                // a time, otherwise we get error 3 (already active) in onResolveFailed.
                else -> resolveQueue.resolveOrEnqueue(serviceInfo, createResolveListener())
            }
        }

        override fun onServiceLost(serviceInfo: NsdServiceInfo?) {
            Log.w(TAG, "Service lost: $serviceInfo")
            // We can't see this device via mdns. This probably means it's not reachable anymore
            // but we do nothing here since we have other ways to do detect unreachable devices
            // that hopefully will also trigger.
        }

        override fun onDiscoveryStopped(serviceType: String?) {
            Log.i(TAG, "MDNS discovery stopped: $serviceType")
            clearDiscovery(this)
        }

        override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
            Log.e(TAG, "MDNS discovery start failed: $errorCode")
            clearDiscovery(this)
        }

        override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {
            Log.e(TAG, "MDNS discovery stop failed: $errorCode")
        }
    }

    /**
     * Returns a new listener instance since NsdManager wants a different listener each time you call resolveService
     */
    private fun createResolveListener() = object : NsdManager.ResolveListener {
        override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
            Log.w(TAG, "MDNS error $errorCode resolving service: $serviceInfo")
        }

        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
            Log.i(TAG, "MDNS successfully resolved $serviceInfo")

            // Discovery can have been stopped while this resolve was in flight.
            // Do not leak our identity to a service discovered on an untrusted network.
            if (!networkTrustPolicy.isCurrentNetworkTrusted()) {
                Log.i(TAG, "Ignoring MDNS result on an untrusted network")
                return
            }

            // Bind to the network the service was found on: right after connecting to a wifi the
            // default network can still be cellular, which would make the packet fail or get lost.
            val network = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) serviceInfo.network else null
            onDeviceFound(serviceInfo.preferredAddress(), network)
        }
    }

    private companion object {
        const val TAG = "MdnsDiscovery"
        const val SERVICE_TYPE = "_kdeconnect._udp"
        val DiscoveryTimeout = 30.seconds
    }
}
