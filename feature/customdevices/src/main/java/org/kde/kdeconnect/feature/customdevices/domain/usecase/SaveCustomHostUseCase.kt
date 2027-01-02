/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.model.HostError
import org.kde.kdeconnect.feature.customdevices.domain.repository.CustomDevicesRepository

class SaveCustomHostUseCase(
    private val customDevicesRepository: CustomDevicesRepository,
    private val dispatchers: AppDispatchers,
) {
    /**
     * Adds the host, or puts it in the place of [replacing].
     * Returns why it can't be saved, or null if it was.
     */
    suspend operator fun invoke(
        text: String,
        replacing: DeviceHost? = null,
    ): HostError? = withContext(dispatchers.io) {
        val host = DeviceHost.parse(text.trim())
        val otherHosts = customDevicesRepository.getHosts().filter { it != replacing }
        when (host) {
            null -> HostError.Invalid
            in otherHosts -> HostError.Duplicate
            else -> {
                customDevicesRepository.setHosts(otherHosts + host)
                null
            }
        }
    }
}
