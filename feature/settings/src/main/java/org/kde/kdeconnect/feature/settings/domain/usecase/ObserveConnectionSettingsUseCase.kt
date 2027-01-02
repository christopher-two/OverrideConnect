/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.feature.settings.domain.model.ConnectionSettings
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository

class ObserveConnectionSettingsUseCase(
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val customDeviceHosts: CustomDeviceHosts,
    private val serviceSettingsRepository: ServiceSettingsRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(): Flow<ConnectionSettings> = combine(
        networkTrustPolicy.observeIsAnyNetworkTrusted(),
        customDeviceHosts.observeHosts().map { it.size },
        serviceSettingsRepository.observeIsBluetoothEnabled(),
        ::ConnectionSettings,
    ).flowOn(dispatchers.io)
}
