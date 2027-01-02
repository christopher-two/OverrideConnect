/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.LastDeviceRepository

class SetLastDeviceUseCase(
    private val lastDeviceRepository: LastDeviceRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String?) =
        withContext(dispatchers.io) { lastDeviceRepository.setLastDeviceId(deviceId) }
}
