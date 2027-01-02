/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.PluginTool
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository

class ObserveDeviceUseCase(
    private val deviceDetailsRepository: DeviceDetailsRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device isn't known. */
    operator fun invoke(deviceId: String): Flow<DeviceDetails?> =
        deviceDetailsRepository.observeDevice(deviceId)
            .map { device -> device?.copy(tools = device.tools.sortedBy(::orderOf)) }
            .distinctUntilChanged()
            .flowOn(dispatchers.io)

    private fun orderOf(tool: PluginTool): Int =
        FIRST_PLUGINS.indexOf(tool.pluginKey).let { if (it < 0) FIRST_PLUGINS.size else it }

    private companion object {
        /** The ones used the most. */
        val FIRST_PLUGINS = listOf(
            PluginKeys.MOUSEPAD,
            PluginKeys.SHARE,
            PluginKeys.RUN_COMMAND,
            PluginKeys.PRESENTER,
            PluginKeys.MPRIS,
        )
    }
}
