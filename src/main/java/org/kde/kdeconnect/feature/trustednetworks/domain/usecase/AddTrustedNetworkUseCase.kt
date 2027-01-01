/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository

class AddTrustedNetworkUseCase(
    private val trustedNetworksRepository: TrustedNetworksRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(network: String) = withContext(dispatchers.io) {
        val networks = trustedNetworksRepository.getNetworks()
        if (network !in networks) trustedNetworksRepository.setNetworks(networks + network)
    }
}
