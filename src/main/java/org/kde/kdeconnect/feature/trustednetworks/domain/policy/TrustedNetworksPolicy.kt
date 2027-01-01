/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.policy

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.WifiNetworkRepository

class TrustedNetworksPolicy(
    private val trustedNetworksRepository: TrustedNetworksRepository,
    private val wifiNetworkRepository: WifiNetworkRepository,
) : NetworkTrustPolicy {

    // A network that can't be identified can't be compared with the list, so all of them are trusted
    override fun isAnyNetworkTrusted(): Boolean =
        !wifiNetworkRepository.canIdentifyNetwork() || trustedNetworksRepository.isAnyNetworkTrusted()

    override fun observeIsAnyNetworkTrusted(): Flow<Boolean> =
        trustedNetworksRepository.observeIsAnyNetworkTrusted().map { isAnyNetworkTrusted() }

    override fun isCurrentNetworkTrusted(): Boolean {
        if (isAnyNetworkTrusted()) return true
        val trustedNetworks = trustedNetworksRepository.getNetworks()
        return trustedNetworks.isNotEmpty() && wifiNetworkRepository.getCurrentNetwork() in trustedNetworks
    }
}
