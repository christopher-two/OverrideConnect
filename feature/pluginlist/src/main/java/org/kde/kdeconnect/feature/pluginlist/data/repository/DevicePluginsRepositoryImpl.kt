/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.device.observeDevice
import org.kde.kdeconnect.core.device.observePluginChanges
import org.kde.kdeconnect.feature.pluginlist.domain.model.DevicePlugins
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSummary
import org.kde.kdeconnect.feature.pluginlist.domain.repository.DevicePluginsRepository
import org.kde.kdeconnect.core.device.plugin.PluginFactory

class DevicePluginsRepositoryImpl(
    private val deviceRepository: DeviceRepository,
    private val pluginFactory: PluginFactory,
) : DevicePluginsRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observePlugins(deviceId: String): Flow<DevicePlugins?> = deviceRepository.observeDevice(deviceId)
        .flatMapLatest { it?.observePlugins() ?: flowOf(null) }
        .distinctUntilChanged()

    private fun Device.observePlugins(): Flow<DevicePlugins> = combine(
        nameFlow,
        isReachableFlow,
        pairStatusFlow,
        observePluginChanges(),
    ) { name, isReachable, pairState, _ ->
        val isConnected = isReachable && pairState == PairState.Paired
        DevicePlugins(
            deviceName = name,
            plugins = pluginFactory.sortPluginList(supportedPlugins).map { key -> toPluginSummary(key, isConnected) },
        )
    }

    override fun setPluginEnabled(deviceId: String, pluginKey: String, isEnabled: Boolean) {
        deviceRepository.getDevice(deviceId)?.setPluginEnabled(pluginKey, isEnabled)
    }

    private fun Device.toPluginSummary(pluginKey: String, isConnected: Boolean): PluginSummary {
        val info = pluginFactory.getPluginInfo(pluginKey)
        val isEnabled = isPluginEnabled(pluginKey)
        return PluginSummary(
            key = pluginKey,
            name = info.displayName,
            description = info.description,
            isEnabled = isEnabled,
            canOpenSettings = isEnabled && info.hasSettings && isConnected,
        )
    }
}
