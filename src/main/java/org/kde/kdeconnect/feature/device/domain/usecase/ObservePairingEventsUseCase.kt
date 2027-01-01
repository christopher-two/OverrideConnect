/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository

class ObservePairingEventsUseCase(
    private val deviceDetailsRepository: DeviceDetailsRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(deviceId: String): Flow<PairingEvent> =
        deviceDetailsRepository.observePairingEvents(deviceId).flowOn(dispatchers.io)
}
