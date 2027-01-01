/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.permissions.usecase

import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.permissions.AppPermission

/** Puts to work what was waiting for a permission of the app. */
class ApplyGrantedPermissionUseCase(
    private val refreshConnections: RefreshConnectionsUseCase,
    private val deviceRepository: DeviceRepository,
) {
    suspend operator fun invoke(permission: AppPermission) = when (permission) {
        AppPermission.LocalNetwork -> refreshConnections()
        AppPermission.Notifications -> deviceRepository.reloadAllPlugins()
    }
}
