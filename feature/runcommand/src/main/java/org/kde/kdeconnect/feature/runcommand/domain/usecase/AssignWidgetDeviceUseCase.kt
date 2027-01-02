/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandWidgetRepository

class AssignWidgetDeviceUseCase(
    private val commandWidgetRepository: CommandWidgetRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(widgetId: Int, deviceId: String) =
        withContext(dispatchers.io) { commandWidgetRepository.assignDevice(widgetId, deviceId) }
}
