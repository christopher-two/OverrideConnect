/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository

class FakeTrustedNetworksRepository(
    anyNetworkTrusted: Boolean = true,
    private var networks: List<String> = emptyList(),
) : TrustedNetworksRepository {

    private val anyNetworkTrusted = MutableStateFlow(anyNetworkTrusted)

    override fun isAnyNetworkTrusted(): Boolean = anyNetworkTrusted.value

    override fun observeIsAnyNetworkTrusted(): Flow<Boolean> = anyNetworkTrusted

    override fun setAnyNetworkTrusted(trusted: Boolean) {
        anyNetworkTrusted.value = trusted
    }

    override fun getNetworks(): List<String> = networks

    override fun setNetworks(networks: List<String>) {
        this.networks = networks
    }
}
