/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.util.Log
import androidx.annotation.WorkerThread
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.security.TrustedDevices

/**
 * Holds the devices for as long as the process lives. The link providers report to it, as their
 * [ConnectionReceiver], each link that is made or lost.
 */
class DeviceRepositoryImpl(
    private val deviceFactory: DeviceFactory,
    private val trustedDevices: TrustedDevices,
    dispatchers: AppDispatchers,
) : DeviceRepository, ConnectionReceiver {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val devices = ConcurrentHashMap<String, Device>()

    // Devices are mutable, so a StateFlow with the list would take most changes for the same value
    private val changeCount = MutableStateFlow(0L)

    private val pairingCallback = object : PairingCallback {
        override fun incomingPairRequest() = notifyChange()

        override fun pairingSuccessful() = notifyChange()

        override fun pairingFailed(error: String) = notifyChange()

        override fun unpaired(device: Device) {
            notifyChange()
            if (!device.isReachable) {
                scheduleForDeletion(device)
            }
        }
    }

    override fun getDevices(): List<Device> = devices.values.toList()

    override fun getDevice(deviceId: String?): Device? = deviceId?.let(devices::get)

    override fun observeDevices(): Flow<List<Device>> = changeCount.map { getDevices() }

    override fun reloadAllPlugins() {
        scope.launch {
            getDevices().forEach(Device::reloadPluginsFromSettings)
        }
    }

    /** Loads the paired devices, and forgets those whose certificate is no longer valid. */
    fun loadRememberedDevices() {
        trustedDevices.getAll().forEach { deviceId ->
            Log.d(TAG, "Loading device $deviceId")
            try {
                val device = deviceFactory.createRemembered(deviceId)
                checkValidity(device.certificate as X509Certificate)
                add(deviceId, device)
            } catch (e: CertificateException) {
                Log.w(TAG, "Couldn't load the certificate for a remembered device. Removing from trusted list.", e)
                trustedDevices.remove(deviceId)
            }
        }
        notifyChange()
    }

    @WorkerThread
    @Throws(CertificateException::class)
    override fun onConnectionReceived(link: BaseLink) {
        val device = devices[link.deviceId]
        if (device != null) {
            device.addLink(link)
        } else {
            add(link.deviceId, deviceFactory.createDiscovered(link))
        }
        notifyChange()
    }

    @WorkerThread
    override fun onConnectionLost(link: BaseLink) {
        Log.i(TAG, "Connection lost, deviceId: ${link.deviceId}")
        val device = devices[link.deviceId]
        if (device != null) {
            device.removeLink(link)
            if (!device.isReachable && !device.isPaired) {
                scheduleForDeletion(device)
            }
        } else {
            Log.d(TAG, "Removing connection to unknown device")
        }
        notifyChange()
    }

    @WorkerThread
    override fun onDeviceInfoUpdated(deviceInfo: DeviceInfo) {
        val device = devices[deviceInfo.id]
        if (device == null) {
            Log.e(TAG, "onDeviceInfoUpdated for an unknown device")
            return
        }
        if (device.updateDeviceInfo(deviceInfo)) {
            notifyChange()
        }
    }

    private fun add(deviceId: String, device: Device) {
        devices[deviceId] = device
        device.addPairingCallback(pairingCallback)
    }

    private fun notifyChange() = changeCount.update { it + 1 }

    private fun checkValidity(certificate: X509Certificate) {
        val now = Date()
        if (now < certificate.notBefore) {
            throw CertificateException("Certificate not effective yet: ${certificate.notBefore}")
        }
        if (now > certificate.notAfter) {
            throw CertificateException("Certificate already expired: ${certificate.notAfter}")
        }
    }

    private fun scheduleForDeletion(device: Device) {
        // Note: By this point the `devices` map should be the only reference to `device`, so it
        //       should get garbage collected after removing it here. However, it's easy to leak
        //       references to Device from views, preventing them from being freed. You can use the
        //       debugger to check for alive instances of `Device` after a device is supposed to be
        //       destroyed to make sure we don't have leaks. Note that you might need to trigger
        //       `Runtime.getRuntime().gc()` to actually make them disappear. If we have leaks,
        //       deleting devices from the map is actually counterproductive because each time we
        //       detect the same device, a new Device object will be created (and leaked again).
        Log.i(TAG, "Scheduled for deletion: $device, paired: ${device.isPaired}, reachable: ${device.isReachable}")
        scope.launch {
            delay(DeletionDelay)
            if (device.isReachable || device.isPaired) {
                Log.i(TAG, "Not deleting device, paired: ${device.isPaired}, reachable: ${device.isReachable}: $device")
                return@launch
            }
            Log.i(TAG, "Deleting unpaired and unreachable device: $device")
            device.removePairingCallback(pairingCallback)
            devices.remove(device.deviceId, device)
            notifyChange()
        }
    }

    private companion object {
        const val TAG = "DeviceRepository"
        val DeletionDelay = 1.seconds
    }
}
