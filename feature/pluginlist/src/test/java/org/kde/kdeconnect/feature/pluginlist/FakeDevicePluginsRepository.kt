/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.pluginlist.domain.model.DevicePlugins
import org.kde.kdeconnect.feature.pluginlist.domain.repository.DevicePluginsRepository

class FakeDevicePluginsRepository(plugins: DevicePlugins?) : DevicePluginsRepository {

    private val plugins = MutableStateFlow(plugins)

    override fun observePlugins(deviceId: String): Flow<DevicePlugins?> = plugins

    override fun setPluginEnabled(deviceId: String, pluginKey: String, isEnabled: Boolean) = plugins.update { device ->
        device?.copy(
            plugins = device.plugins.map { if (it.key == pluginKey) it.copy(isEnabled = isEnabled) else it }
        )
    }
}
