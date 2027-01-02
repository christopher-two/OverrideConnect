/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApps
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository

class GetNotificationAppsUseCase(
    private val notificationAppRepository: NotificationAppRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(): NotificationApps = withContext(dispatchers.io) {
        NotificationApps(notificationAppRepository.getApps(), notificationAppRepository.areEnabledByDefault)
    }
}
