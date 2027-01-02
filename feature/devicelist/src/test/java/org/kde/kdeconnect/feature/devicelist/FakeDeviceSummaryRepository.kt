/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.repository.DeviceSummaryRepository

class FakeDeviceSummaryRepository(vararg devices: DeviceSummary) : DeviceSummaryRepository {

    val devices = MutableStateFlow(devices.toList())

    override fun observeDevices(): Flow<List<DeviceSummary>> = devices
}
