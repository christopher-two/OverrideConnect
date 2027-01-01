/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands
import org.kde.kdeconnect.feature.runcommand.domain.repository.RunCommandRepository

class ObserveRemoteCommandsUseCase(
    private val runCommandRepository: RunCommandRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device is gone or can't run commands. */
    operator fun invoke(deviceId: String): Flow<RemoteCommands?> =
        runCommandRepository.observeCommands(deviceId).distinctUntilChanged().flowOn(dispatchers.io)
}
