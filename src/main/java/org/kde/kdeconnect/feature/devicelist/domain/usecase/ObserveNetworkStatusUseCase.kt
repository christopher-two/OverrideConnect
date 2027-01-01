/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.NetworkAvailability
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.feature.devicelist.domain.model.NetworkStatus

class ObserveNetworkStatusUseCase(
    private val networkAvailability: NetworkAvailability,
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val dispatchers: AppDispatchers,
) {
    /** @param rechecks each value checks again whether the network is trusted, which nothing tells about */
    operator fun invoke(rechecks: Flow<*>): Flow<NetworkStatus> =
        combine(networkAvailability.isAvailable, rechecks) { isAvailable, _ ->
            NetworkStatus(isAvailable, networkTrustPolicy.isCurrentNetworkTrusted())
        }.flowOn(dispatchers.io)
}
