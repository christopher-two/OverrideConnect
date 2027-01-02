/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository

/** For the apps that there are, and for those that are installed later. */
class SetAllNotificationAppsEnabledUseCase(
    private val notificationAppRepository: NotificationAppRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(areEnabled: Boolean) =
        withContext(dispatchers.io) { notificationAppRepository.areEnabledByDefault = areEnabled }
}
