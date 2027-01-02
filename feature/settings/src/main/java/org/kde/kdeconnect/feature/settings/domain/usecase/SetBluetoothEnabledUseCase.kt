/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class SetBluetoothEnabledUseCase(
    private val serviceSettingsRepository: ServiceSettingsRepository,
    private val refreshConnections: RefreshConnectionsUseCase,
    private val dispatchers: AppDispatchers,
) {
    /** Returns false, without changing anything, if it can't be enabled without asking for a permission. */
    suspend operator fun invoke(isEnabled: Boolean): Boolean {
        val isAllowed = withContext(dispatchers.io) {
            val isAllowed = !isEnabled || serviceSettingsRepository.hasBluetoothPermissions()
            if (isAllowed) serviceSettingsRepository.setBluetoothEnabled(isEnabled)
            isAllowed
        }
        if (isAllowed) refreshConnections()
        return isAllowed
    }
}
