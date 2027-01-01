/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class FakeServiceSettingsRepository(var hasPermissions: Boolean = true) : ServiceSettingsRepository {

    val isBluetoothEnabled = MutableStateFlow(false)
    private val notification = MutableStateFlow(ServiceNotification.Shown)

    override fun observeIsBluetoothEnabled(): Flow<Boolean> = isBluetoothEnabled

    override fun setBluetoothEnabled(isEnabled: Boolean) {
        isBluetoothEnabled.value = isEnabled
    }

    override fun hasBluetoothPermissions(): Boolean = hasPermissions

    override fun observeNotification(): Flow<ServiceNotification> = notification

    override fun setNotificationVisible(isVisible: Boolean) {
        notification.value = if (isVisible) ServiceNotification.Shown else ServiceNotification.Hidden
    }
}
