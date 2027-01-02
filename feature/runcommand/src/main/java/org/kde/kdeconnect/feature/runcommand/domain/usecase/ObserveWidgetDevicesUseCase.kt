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
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandWidgetRepository

class ObserveWidgetDevicesUseCase(
    private val commandWidgetRepository: CommandWidgetRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(): Flow<List<WidgetDevice>> =
        commandWidgetRepository.observeDevices().distinctUntilChanged().flowOn(dispatchers.io)
}
