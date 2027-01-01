/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository

class SetNotificationPrivacyUseCase(
    private val notificationAppRepository: NotificationAppRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(packageName: String, privacy: NotificationPrivacy) =
        withContext(dispatchers.io) { notificationAppRepository.setPrivacy(packageName, privacy) }
}
