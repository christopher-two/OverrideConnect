/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.repository

import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission

interface AppPermissionRepository {

    /** True as well where Android doesn't ask for [permission]. */
    fun isGranted(permission: AppPermission): Boolean

    fun wasRequested(permission: AppPermission): Boolean

    fun markAsRequested(permission: AppPermission)
}
