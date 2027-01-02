/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.Context
import android.util.Log
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.core.security.TrustedDevices

class DeviceFactoryImpl(
    private val context: Context,
    private val dispatchers: AppDispatchers,
    private val pairingNotifier: PairingNotifier,
    private val trustedDevices: TrustedDevices,
    private val deviceStats: DeviceStats,
    private val pluginFactory: PluginFactory,
    private val deviceCertificate: DeviceCertificate,
) : DeviceFactory {

    override fun createRemembered(deviceId: String): Device {
        val info = trustedDevices.loadInfo(deviceId)
        Log.i(TAG, "Loading trusted device: ${info.name}")
        // All the plugins may be supported until it connects and tells its capabilities
        return create(info, PairState.Paired, pluginFactory.availablePlugins)
    }

    override fun createDiscovered(link: BaseLink): Device {
        val info = link.deviceInfo
        Log.i(TAG, "Creating untrusted device: ${info.name}")
        val plugins = pluginFactory.pluginsForCapabilities(
            info.incomingCapabilities.orEmpty(),
            info.outgoingCapabilities.orEmpty(),
        )
        // A device that isn't paired only exists while it has a link
        return create(info, PairState.NotPaired, plugins).also { it.addLink(link) }
    }

    private fun create(info: DeviceInfo, pairState: PairState, supportedPlugins: Set<String>) = Device(
        context = context,
        deviceInfo = info,
        initialPairState = pairState,
        supportedPlugins = supportedPlugins,
        dispatchers = dispatchers,
        pairingNotifier = pairingNotifier,
        trustedDevices = trustedDevices,
        deviceStats = deviceStats,
        pluginFactory = pluginFactory,
        deviceCertificate = deviceCertificate,
    )

    private companion object {
        const val TAG = "DeviceFactory"
    }
}
