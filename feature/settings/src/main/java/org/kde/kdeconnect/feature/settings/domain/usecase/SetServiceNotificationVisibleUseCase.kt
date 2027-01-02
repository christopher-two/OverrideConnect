/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class SetServiceNotificationVisibleUseCase(
    private val serviceSettingsRepository: ServiceSettingsRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(isVisible: Boolean) = withContext(dispatchers.io) {
        serviceSettingsRepository.setNotificationVisible(isVisible)
    }
}
