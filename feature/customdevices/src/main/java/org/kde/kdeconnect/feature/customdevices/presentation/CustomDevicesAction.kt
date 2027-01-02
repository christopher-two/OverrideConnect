/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import org.kde.kdeconnect.core.connection.DeviceHost

sealed interface CustomDevicesAction {
    data class NewHostChange(val text: String) : CustomDevicesAction
    data object AddDevice : CustomDevicesAction

    data class StartEditing(val host: DeviceHost) : CustomDevicesAction
    data class EditedHostChange(val text: String) : CustomDevicesAction
    data object ConfirmEditing : CustomDevicesAction
    data object DismissEditing : CustomDevicesAction

    data class DeleteDevice(val host: DeviceHost) : CustomDevicesAction
    data class UndoDeletion(val host: DeviceHost) : CustomDevicesAction
}
