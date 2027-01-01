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

class RemoveCustomHostUseCase(
    private val customDevicesRepository: CustomDevicesRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Returns whether the host was in the list. */
    suspend operator fun invoke(host: DeviceHost): Boolean = withContext(dispatchers.io) {
        val hosts = customDevicesRepository.getHosts()
        val isListed = host in hosts
        if (isListed) customDevicesRepository.setHosts(hosts - host)
        isListed
    }
}
