/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.repository.AppPermissionRepository

class AppPermissionRepositoryImpl(private val context: Context) : AppPermissionRepository {

    private val preferences: SharedPreferences
        get() = context.getSharedPreferences("permission_prefs", Context.MODE_PRIVATE)

    override fun isGranted(permission: AppPermission): Boolean {
        val firstVersion = when (permission) {
            AppPermission.LocalNetwork -> Build.VERSION_CODES.CINNAMON_BUN
            AppPermission.Notifications -> Build.VERSION_CODES.TIRAMISU
        }
        return Build.VERSION.SDK_INT < firstVersion ||
            ContextCompat.checkSelfPermission(context, permission.androidName) == PackageManager.PERMISSION_GRANTED
    }

    override fun wasRequested(permission: AppPermission): Boolean =
        preferences.getBoolean(permission.androidName, false)

    override fun markAsRequested(permission: AppPermission) =
        preferences.edit { putBoolean(permission.androidName, true) }
}
