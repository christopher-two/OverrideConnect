/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList

data class DeviceListState(
    val isLoading: Boolean = true,
    /** What the other devices call this one. */
    val thisDeviceName: String = "",
    val warnings: List<DeviceListWarning> = emptyList(),
    val devices: DeviceList = DeviceList(),
    val isRefreshing: Boolean = false,
) {
    val isEmpty: Boolean
        get() = devices.connected.isEmpty() && devices.nearby.isEmpty() && devices.remembered.isEmpty()
}
