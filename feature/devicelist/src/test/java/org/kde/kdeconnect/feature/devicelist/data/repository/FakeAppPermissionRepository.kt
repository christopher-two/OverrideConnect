/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.data.repository

import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.repository.AppPermissionRepository

class FakeAppPermissionRepository(vararg granted: AppPermission) : AppPermissionRepository {

    val granted = granted.toMutableSet()
    val requested = mutableSetOf<AppPermission>()

    override fun isGranted(permission: AppPermission): Boolean = permission in granted

    override fun wasRequested(permission: AppPermission): Boolean = permission in requested

    override fun markAsRequested(permission: AppPermission) {
        requested += permission
    }
}
