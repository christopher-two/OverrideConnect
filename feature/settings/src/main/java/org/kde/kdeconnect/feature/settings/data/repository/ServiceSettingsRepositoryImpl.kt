/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.notifications.PersistentNotification
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.connection.ConnectionPreferences
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class ServiceSettingsRepositoryImpl(
    private val context: Context,
    private val preferences: SharedPreferences,
) : ServiceSettingsRepository {

    override fun observeIsBluetoothEnabled(): Flow<Boolean> =
        preferences.observeKeys(setOf(ConnectionPreferences.KEY_BLUETOOTH_ENABLED))
            .map { preferences.getBoolean(ConnectionPreferences.KEY_BLUETOOTH_ENABLED, false) }
            .distinctUntilChanged()

    override fun setBluetoothEnabled(isEnabled: Boolean) =
        preferences.edit { putBoolean(ConnectionPreferences.KEY_BLUETOOTH_ENABLED, isEnabled) }

    override fun hasBluetoothPermissions(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || BLUETOOTH_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    override fun observeNotification(): Flow<ServiceNotification> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return flowOf(ServiceNotification.ManagedBySystem)
        return preferences.observeKeys(setOf(PersistentNotification.KEY_PERSISTENT_NOTIFICATION))
            .map {
                if (PersistentNotification.isPersistentNotificationEnabled(context)) {
                    ServiceNotification.Shown
                } else {
                    ServiceNotification.Hidden
                }
            }
            .distinctUntilChanged()
    }

    override fun setNotificationVisible(isVisible: Boolean) =
        PersistentNotification.setPersistentNotificationEnabled(context, isVisible)

    private companion object {
        val BLUETOOTH_PERMISSIONS = listOf(
            "android.permission.BLUETOOTH_CONNECT",
            "android.permission.BLUETOOTH_SCAN",
        )
    }
}
