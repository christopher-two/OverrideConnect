/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.feature.trustednetworks.domain.model.TrustedNetworks
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.WifiNetworkRepository

class GetTrustedNetworksUseCase(
    private val trustedNetworksRepository: TrustedNetworksRepository,
    private val wifiNetworkRepository: WifiNetworkRepository,
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(): TrustedNetworks = withContext(dispatchers.io) {
        TrustedNetworks(
            isAnyNetworkTrusted = networkTrustPolicy.isAnyNetworkTrusted(),
            names = trustedNetworksRepository.getNetworks(),
            currentNetwork = wifiNetworkRepository.getCurrentNetwork(),
        )
    }
}
