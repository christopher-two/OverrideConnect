/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission

sealed interface DeviceListAction {
    data object ScreenStarted : DeviceListAction

    /** The user may come from the settings, or from answering a permission request. */
    data object ScreenResumed : DeviceListAction
    data object Refresh : DeviceListAction

    /** @param canExplain what Android says about explaining the permission before asking for it again */
    data class RequestPermission(val permission: AppPermission, val canExplain: Boolean) : DeviceListAction
    data class PermissionGranted(val permission: AppPermission) : DeviceListAction
}
