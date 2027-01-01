/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandWidgetRepository
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetRenderer
import org.kde.kdeconnect.plugins.runcommand.WidgetDevicePreferences

class CommandWidgetRepositoryImpl(
    private val deviceRepository: DeviceRepository,
    private val widgetRenderer: RunCommandWidgetRenderer,
    private val widgetDevicePreferences: WidgetDevicePreferences,
) : CommandWidgetRepository {

    override fun observeDevices(): Flow<List<WidgetDevice>> = deviceRepository.observeDevices().map { devices ->
        devices.filter(Device::isPaired)
            .map { WidgetDevice(id = it.deviceId, name = it.name) }
            .sortedBy { it.name.lowercase() }
    }

    override fun assignDevice(widgetId: Int, deviceId: String) {
        widgetDevicePreferences.setDeviceId(widgetId, deviceId)
        widgetRenderer.render(widgetId)
    }
}
