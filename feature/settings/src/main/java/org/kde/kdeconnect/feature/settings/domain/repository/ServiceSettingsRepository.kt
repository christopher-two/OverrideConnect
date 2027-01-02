/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification

interface ServiceSettingsRepository {

    /** Emits the current value and then every change. */
    fun observeIsBluetoothEnabled(): Flow<Boolean>

    fun setBluetoothEnabled(isEnabled: Boolean)

    fun hasBluetoothPermissions(): Boolean

    /** Emits the current value and then every change. */
    fun observeNotification(): Flow<ServiceNotification>

    fun setNotificationVisible(isVisible: Boolean)
}
