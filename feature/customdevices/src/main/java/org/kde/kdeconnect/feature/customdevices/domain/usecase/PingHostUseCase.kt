/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.HostReachabilityRepository

class PingHostUseCase(
    private val hostReachabilityRepository: HostReachabilityRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Returns the milliseconds the host took to answer, or null if it can't be reached. */
    suspend operator fun invoke(host: DeviceHost): Long? = withContext(dispatchers.io) {
        hostReachabilityRepository.ping(host)
    }
}
