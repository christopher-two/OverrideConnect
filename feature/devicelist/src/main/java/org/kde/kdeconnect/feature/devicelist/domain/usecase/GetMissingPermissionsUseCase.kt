/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.repository.AppPermissionRepository

class GetMissingPermissionsUseCase(
    private val appPermissionRepository: AppPermissionRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(): Set<AppPermission> = withContext(dispatchers.io) {
        AppPermission.entries.filterNot(appPermissionRepository::isGranted).toSet()
    }
}
