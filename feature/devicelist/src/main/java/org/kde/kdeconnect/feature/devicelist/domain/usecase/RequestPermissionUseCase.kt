/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.PermissionRequest
import org.kde.kdeconnect.feature.devicelist.domain.repository.AppPermissionRepository

class RequestPermissionUseCase(
    private val appPermissionRepository: AppPermissionRepository,
    private val dispatchers: AppDispatchers,
) {
    /** @param canExplain Android says that the user rejected it once, and that it can still be asked for */
    suspend operator fun invoke(permission: AppPermission, canExplain: Boolean): PermissionRequest =
        withContext(dispatchers.io) {
            if (appPermissionRepository.wasRequested(permission) && !canExplain) {
                PermissionRequest.OpenAppSettings
            } else {
                appPermissionRepository.markAsRequested(permission)
                PermissionRequest.AskForIt
            }
        }
}
