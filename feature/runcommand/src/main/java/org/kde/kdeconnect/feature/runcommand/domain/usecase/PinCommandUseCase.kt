/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandShortcutRepository

class PinCommandUseCase(
    private val commandShortcutRepository: CommandShortcutRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String, command: RemoteCommand) =
        withContext(dispatchers.io) { commandShortcutRepository.pin(deviceId, command) }
}
