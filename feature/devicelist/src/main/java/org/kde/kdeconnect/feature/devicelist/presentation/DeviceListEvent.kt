/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission

sealed interface DeviceListEvent {
    data class RequestPermission(val permission: AppPermission) : DeviceListEvent
    data object OpenAppSettings : DeviceListEvent
}
