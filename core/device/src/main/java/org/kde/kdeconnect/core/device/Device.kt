/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.Context
import android.util.Log
import androidx.annotation.AnyThread
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import java.security.cert.CertificateException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.PacketReceiver
import org.kde.kdeconnect.core.connection.SendResult
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.Plugin.Companion.getPluginKey
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback
import org.kde.kdeconnect.core.security.DeviceCertificate
import java.io.IOException
import java.security.cert.Certificate
import java.util.concurrent.ConcurrentMap
import java.util.concurrent.CopyOnWriteArrayList
import org.kde.kdeconnect.core.security.TrustedDevices

class Device internal constructor(
    val context: Context,
    deviceInfo: DeviceInfo,
    initialPairState: PairState,
    supportedPlugins: Set<String>,
    /** For the plugins too, as they can't be given theirs: [PluginFactory] creates them by their class. */
    val dispatchers: AppDispatchers,
    private val pairingNotifier: PairingNotifier,
    private val trustedDevices: TrustedDevices,
    private val deviceStats: DeviceStats,
    pluginFactory: PluginFactory,
    deviceCertificate: DeviceCertificate,
) : PacketReceiver {
    @VisibleForTesting
    val deviceInfo: DeviceInfo = deviceInfo

    @VisibleForTesting
    val pairingHandler =
        PairingHandler(this, createDefaultPairingCallback(), initialPairState, dispatchers, deviceCertificate)

    private val links = CopyOnWriteArrayList<BaseLink>()

    /**
     * Same as [isReachable], but observable. It gets updated after the plugins have been
     * loaded (on connection) or destroyed (on disconnection).
     */
    val isReachableFlow: StateFlow<Boolean>
        field = MutableStateFlow(false)

    /**
     * Same as [name], but observable, so the UI can follow renames of the remote device.
     */
    val nameFlow: StateFlow<String>
        field = MutableStateFlow(deviceInfo.name)

    private val plugins = DevicePlugins(this, supportedPlugins, pluginFactory, trustedDevices)

    /** See [DevicePlugins.supported]. */
    val supportedPlugins: Set<String>
        get() = plugins.supported

    /** See [DevicePlugins.loaded]. */
    val loadedPlugins: ConcurrentMap<String, Plugin>
        get() = plugins.loaded

    /** See [DevicePlugins.withoutPermissions]. */
    val pluginsWithoutPermissions: ConcurrentMap<String, Plugin>
        get() = plugins.withoutPermissions

    /** See [DevicePlugins.withoutOptionalPermissions]. */
    val pluginsWithoutOptionalPermissions: ConcurrentMap<String, Plugin>
        get() = plugins.withoutOptionalPermissions

    private val pairingCallbacks = CopyOnWriteArrayList<PairingCallback>()

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val sendQueue = PacketSendQueue(scope) { np, callback -> sendPacketBlocking(np, callback) }

    /** Hold it to modify [links], or to use [sendQueue], so that it always runs while there are links. */
    private val connectionLock = Any()

    fun supportsPacketType(type: String): Boolean =
        NetworkPacket.PROTOCOL_PACKET_TYPES.contains(type) || deviceInfo.incomingCapabilities?.contains(type) ?: true

    fun canSendPacketType(type: String): Boolean =
        NetworkPacket.PROTOCOL_PACKET_TYPES.contains(type) || deviceInfo.outgoingCapabilities?.contains(type) ?: true

    val name: String
        get() = deviceInfo.name

    val deviceType: DeviceType
        get() = deviceInfo.type

    val protocolVersion: Int
        get() = deviceInfo.protocolVersion

    val deviceId: String
        get() = deviceInfo.id

    val certificate: Certificate
        get() = deviceInfo.certificate

    val verificationKey: String?
        get() = pairingHandler.verificationKey()

    // Returns 0 if the version matches, < 0 if it is older or > 0 if it is newer
    fun compareProtocolVersion(): Int =
        deviceInfo.protocolVersion - DeviceInfo.PROTOCOL_VERSION

    val isPaired: Boolean
        get() = pairingHandler.state == PairState.Paired

    val pairStatus : PairState
        get() = pairingHandler.state

    /** Same as [pairStatus], but observable. */
    val pairStatusFlow: StateFlow<PairState>
        get() = pairingHandler.stateFlow

    fun addPairingCallback(callback: PairingCallback) = pairingCallbacks.add(callback)

    fun removePairingCallback(callback: PairingCallback) = pairingCallbacks.remove(callback)

    fun requestPairing() = pairingHandler.requestPairing()

    fun unpair() = pairingHandler.unpair()

    /* This method is called after accepting pair request form GUI */
    fun acceptPairing() {
        Log.i("Device", "Accepted pair request started by the other device")
        pairingHandler.acceptPairing()
    }

    /* This method is called after rejecting pairing from GUI */
    fun cancelPairing() {
        Log.i("Device", "This side cancelled the pair request")
        pairingHandler.cancelPairing()
    }

    private fun createDefaultPairingCallback(): PairingCallback {
        return object : PairingCallback {
            override fun incomingPairRequest() {
                pairingNotifier.show(this@Device)
                pairingCallbacks.forEach(PairingCallback::incomingPairRequest)
            }

            override fun pairingSuccessful() {
                Log.i("Device", "pairing successful, adding to trusted devices list")

                hidePairingNotification()

                // Store current device certificate so we can check it in the future (TOFU)
                trustedDevices.saveInfo(deviceInfo)

                // Store as trusted device
                trustedDevices.add(deviceInfo.id)

                try {
                    reloadPluginsFromSettings()

                    pairingCallbacks.forEach(PairingCallback::pairingSuccessful)
                } catch (e: Exception) {
                    Log.e("Device", "Exception in pairingSuccessful. Not unpairing because saving the trusted device succeeded", e)
                }
            }

            override fun pairingFailed(error: String) {
                hidePairingNotification()
                pairingCallbacks.forEach { it.pairingFailed(error) }
            }

            override fun unpaired(device: Device) {
                assert(device == this@Device)
                Log.i("Device", "unpaired, removing from trusted devices list")
                trustedDevices.remove(deviceInfo.id)

                plugins.notifyUnpaired(context, deviceInfo.id)

                reloadPluginsFromSettings()

                pairingCallbacks.forEach { it.unpaired(this@Device) }
            }
        }
    }

    fun hidePairingNotification() = pairingNotifier.hide(deviceId)

    val isReachable: Boolean
        get() = links.isNotEmpty()

    /**
     * @throws CertificateException if the link uses another certificate than this device. It isn't added, and
     * whoever made it has to close it.
     */
    @Throws(CertificateException::class)
    fun addLink(link: BaseLink) {
        // The user verifies and trusts a single certificate, so all the links must use that one
        if (link.deviceInfo.certificate != deviceInfo.certificate) {
            throw CertificateException("The certificate of the new ${link.name} doesn't match the one of $deviceId")
        }

        val wasEmpty: Boolean
        synchronized(connectionLock) {
            // Start sending before adding the link, as packets can't be queued until then
            sendQueue.start()
            wasEmpty = links.isEmpty()
            // Keep the links sorted by priority
            val index = links.indexOfFirst { it.linkProvider.priority < link.linkProvider.priority }
            if (index == -1) links.add(link) else links.add(index, link)
        }

        link.addPacketReceiver(this)

        val hasChanges = updateDeviceInfo(link.deviceInfo)

        if (hasChanges || wasEmpty) {
            reloadPluginsFromSettings()
        }

        isReachableFlow.value = isReachable
    }

    @WorkerThread
    fun removeLink(link: BaseLink) {
        link.removePacketReceiver(this)
        synchronized(connectionLock) { links.remove(link) }
        Log.i(
            "KDE/Device",
            "removeLink: ${link.linkProvider.name} -> $name active links: ${links.size}"
        )
        if (links.isEmpty()) {
            reloadPluginsFromSettings()
            val unsent = synchronized(connectionLock) {
                // Another link may have been added while we were reloading the plugins
                if (links.isEmpty()) sendQueue.stop() else emptyList()
            }
            sendQueue.fail(unsent)
        }

        isReachableFlow.value = isReachable
    }

    fun updateDeviceInfo(newDeviceInfo: DeviceInfo): Boolean {
        var hasChanges = false
        if (deviceInfo.name != newDeviceInfo.name || deviceInfo.type != newDeviceInfo.type || deviceInfo.protocolVersion != newDeviceInfo.protocolVersion) {
            hasChanges = true
            deviceInfo.name = newDeviceInfo.name
            deviceInfo.type = newDeviceInfo.type
            deviceInfo.protocolVersion = newDeviceInfo.protocolVersion
            nameFlow.value = newDeviceInfo.name
            if (isPaired) {
                trustedDevices.saveInfo(deviceInfo)
            }
        }

        val oldIncomingCapabilities = deviceInfo.incomingCapabilities
        val oldOutgoingCapabilities = deviceInfo.outgoingCapabilities
        val newIncomingCapabilities = newDeviceInfo.incomingCapabilities
        val newOutgoingCapabilities = newDeviceInfo.outgoingCapabilities
        if (
            !newIncomingCapabilities.isNullOrEmpty() &&
            !newOutgoingCapabilities.isNullOrEmpty() &&
            (
                oldIncomingCapabilities != newIncomingCapabilities ||
                oldOutgoingCapabilities != newOutgoingCapabilities
            )
        ) {
            hasChanges = true
            Log.i("updateDeviceInfo", "Updating supported plugins according to new capabilities")
            deviceInfo.outgoingCapabilities = newOutgoingCapabilities
            deviceInfo.incomingCapabilities = newIncomingCapabilities
            plugins.updateCapabilities(newIncomingCapabilities, newOutgoingCapabilities)
        }

        return hasChanges
    }

    override fun onPacketReceived(np: NetworkPacket) {
        deviceStats.countReceived(deviceId, np.type)

        if (NetworkPacket.PACKET_TYPE_PAIR == np.type) {
            Log.i("KDE/Device", "Pair packet")
            pairingHandler.packetReceived(np)
            return
        }

        if (!isPaired) {
            // If it is pair packet, it should be captured by "if" at start
            // If not and device is paired, it should be captured by isPaired
            // Else unpair, this handles the situation when one device unpairs,
            // but other don't know like unpairing when wi-fi is off.

            unpair()
        }

        // The following code when `isPaired == false` is NOT USED.
        // It adds support for receiving packets from not trusted devices,
        // but as of March 2023 no plugin implements "onUnpairedDevicePacketReceived".
        plugins.onPacketReceived(np)
    }

    private val defaultCallback: SendPacketStatusCallback = object : SendPacketStatusCallback() {
        override fun onSuccess() {
        }

        override fun onFailure(e: Throwable) {
            Log.e("Device", "Send packet exception", e)
        }
    }

    /**
     * Send a packet to the device asynchronously
     * @param np The packet
     * @param callback A callback for success/failure
     */
    @AnyThread
    fun sendPacket(np: NetworkPacket, callback: SendPacketStatusCallback) {
        val packet = QueuedPacket(np, callback)
        // Lock so removeLink() can't stop the queue between the check and adding the packet
        val queued = synchronized(connectionLock) { sendQueue.add(packet) }
        if (!queued) {
            sendQueue.fail(listOf(packet))
        }
    }

    @AnyThread
    fun sendPacket(np: NetworkPacket) = sendPacket(np, defaultCallback)

    @WorkerThread
    fun sendPacketBlocking(np: NetworkPacket, callback: SendPacketStatusCallback): Boolean =
        sendPacketBlocking(np, callback, false)

    @WorkerThread
    fun sendPacketBlocking(np: NetworkPacket): Boolean = sendPacketBlocking(np, defaultCallback, false)

    /**
     * Send `np` over one of this device's connected [.links].
     *
     * The payload, if any, gets closed even if the packet can't be sent.
     *
     * @param np                        the packet to send
     * @param callback                  a callback that can receive realtime updates
     * @param sendPayloadFromSameThread when set to true and np contains a Payload, this function
     * won't return until the Payload has been received by the
     * other end, or times out after 10 seconds
     * @return true if the packet was sent ok, false otherwise
     * @see BaseLink.sendPacket
     */
    @WorkerThread
    fun sendPacketBlocking(
        np: NetworkPacket,
        callback: SendPacketStatusCallback,
        sendPayloadFromSameThread: Boolean
    ): Boolean {
        if (!supportsPacketType(np.type)) {
            Log.e("KDE/sendPacket", "Tried to send an unsupported packet type ${np.type} to: ${deviceInfo.name}")
            np.payload?.close()
            return false
        }

        var result = SendResult.NOT_SENT
        for (link in links) {
            result = try {
                link.sendPacket(np, callback, sendPayloadFromSameThread)
            } catch (e: IOException) {
                Log.w("KDE/sendPacket", "Failed to send packet", e)
                SendResult.NOT_SENT
            }
            deviceStats.countSent(deviceId, np.type, result == SendResult.SENT)
            if (result != SendResult.NOT_SENT) break // Sending it again would duplicate it
        }

        if (result == SendResult.NOT_SENT) {
            np.payload?.close()
            Log.e(
                "KDE/sendPacket",
                "No device link (of ${links.size} available) could send the packet. Packet ${np.type} to ${deviceInfo.name} lost!"
            )
        }

        return result == SendResult.SENT
    }

    //
    // Plugin-related functions
    //
    inline fun <reified T : Plugin> getPlugin(): T? = getPlugin(T::class.java)

    fun <T : Plugin> getPlugin(pluginClass: Class<T>): T? {
        val plugin = getPlugin(getPluginKey(pluginClass))
        return plugin?.let(pluginClass::cast)
    }

    fun getPlugin(pluginKey: String): Plugin? = loadedPlugins[pluginKey]

    fun getPluginIncludingWithoutPermissions(pluginKey: String): Plugin? {
        return loadedPlugins[pluginKey] ?: pluginsWithoutPermissions[pluginKey]
    }

    fun setPluginEnabled(pluginKey: String, value: Boolean) = plugins.setEnabled(pluginKey, value)

    fun isPluginEnabled(pluginKey: String): Boolean = plugins.isEnabled(pluginKey)

    fun launchBackgroundReloadPluginsFromSettings() {
        scope.launch { reloadPluginsFromSettings() }
    }

    @WorkerThread
    fun reloadPluginsFromSettings() = plugins.reload()

    /** For the plugins, when something that the screens show about them changes. */
    fun onPluginsChanged() = plugins.notifyChanged()

    fun addPluginsChangedListener(listener: PluginsChangedListener) = plugins.addChangeListener(listener)

    fun removePluginsChangedListener(listener: PluginsChangedListener) = plugins.removeChangeListener(listener)

    fun disconnect() {
        links.forEach(BaseLink::disconnect)
    }

    override fun toString(): String {
        return "Device(name=$name, id=$deviceId)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Device) return false
        // There should never be two instances of Device if they have the same ID
        return deviceId == other.deviceId
    }

    override fun hashCode(): Int {
        return deviceId.hashCode()
    }
}
