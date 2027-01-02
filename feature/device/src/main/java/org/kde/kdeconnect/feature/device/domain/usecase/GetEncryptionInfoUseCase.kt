/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.device.domain.model.EncryptionInfo
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository

class GetEncryptionInfoUseCase(
    private val deviceDetailsRepository: DeviceDetailsRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String): EncryptionInfo? =
        withContext(dispatchers.io) { deviceDetailsRepository.getEncryptionInfo(deviceId) }
}
