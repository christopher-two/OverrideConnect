/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.CustomDevicesRepository

class GetCustomHostsUseCase(
    private val customDevicesRepository: CustomDevicesRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(): List<DeviceHost> = withContext(dispatchers.io) {
        customDevicesRepository.getHosts()
    }
}
