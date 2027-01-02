/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeDevicesAndPlugins
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.repository.DeviceSummaryRepository
import org.kde.kdeconnect.plugins.battery.BatteryPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.share.SharePlugin

class DeviceSummaryRepositoryImpl(
    private val deviceRepository: DeviceRepository,
) : DeviceSummaryRepository {

    /** The battery and the plugins change without the list of devices changing. */
    override fun observeDevices(): Flow<List<DeviceSummary>> = deviceRepository.observeDevicesAndPlugins()
        .map { devices -> devices.map { it.toSummary() } }
        .distinctUntilChanged()

    private fun Device.toSummary(): DeviceSummary {
        val isConnected = isReachable && isPaired
        return DeviceSummary(
            id = deviceId,
            name = name,
            type = deviceType,
            isReachable = isReachable,
            isPaired = isPaired,
            hasNewerProtocol = compareProtocolVersion() > 0,
            batteryPercent = if (isConnected) getPlugin<BatteryPlugin>()?.remoteBatteryInfo?.currentCharge else null,
            canReceiveFiles = isConnected && getPlugin<SharePlugin>() != null,
            canControlMedia = isConnected && getPlugin<MprisPlugin>() != null,
        )
    }
}
