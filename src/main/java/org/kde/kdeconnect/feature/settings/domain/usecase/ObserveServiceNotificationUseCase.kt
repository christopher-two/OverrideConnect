/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class ObserveServiceNotificationUseCase(
    private val serviceSettingsRepository: ServiceSettingsRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(): Flow<ServiceNotification> =
        serviceSettingsRepository.observeNotification().flowOn(dispatchers.io)
}
