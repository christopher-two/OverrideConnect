/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.repository.DeviceSummaryRepository

class ObserveDeviceListUseCase(
    private val deviceSummaryRepository: DeviceSummaryRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(): Flow<DeviceList> =
        deviceSummaryRepository.observeDevices().map(::group).flowOn(dispatchers.io)

    private fun group(devices: List<DeviceSummary>): DeviceList {
        val shown = devices.filter { it.isReachable || it.isPaired }
        return DeviceList(
            connected = shown.filter { it.isReachable && it.isPaired },
            nearby = shown.filter { it.isReachable && !it.isPaired },
            remembered = shown.filter { !it.isReachable },
            hasDuplicateNames = shown.distinctBy { it.name }.size < shown.size,
        )
    }
}
