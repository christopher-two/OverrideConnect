/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandWidgetRepository

class FakeCommandWidgetRepository(devices: List<WidgetDevice>) : CommandWidgetRepository {

    val devices = MutableStateFlow(devices)
    val assigned = mutableMapOf<Int, String>()

    override fun observeDevices(): Flow<List<WidgetDevice>> = devices

    override fun assignDevice(widgetId: Int, deviceId: String) {
        assigned[widgetId] = deviceId
    }
}
