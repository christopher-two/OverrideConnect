/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.policy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.trustednetworks.FakeTrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.FakeWifiNetworkRepository

class TrustedNetworksPolicyTest {

    private fun policy(
        anyTrusted: Boolean = false,
        networks: List<String> = emptyList(),
        canIdentify: Boolean = true,
        current: String? = null,
    ) = TrustedNetworksPolicy(
        FakeTrustedNetworksRepository(anyTrusted, networks),
        FakeWifiNetworkRepository(canIdentify, current),
    )

    @Test
    fun anyNetworkIsTrustedWhenTheUserChoseSo() {
        val policy = policy(anyTrusted = true, current = "Cafe")
        assertTrue(policy.isAnyNetworkTrusted())
        assertTrue(policy.isCurrentNetworkTrusted())
    }

    @Test
    fun anyNetworkIsTrustedWhenNetworksCantBeIdentified() {
        val policy = policy(networks = listOf("Home"), canIdentify = false)
        assertTrue(policy.isAnyNetworkTrusted())
        assertTrue(policy.isCurrentNetworkTrusted())
    }

    @Test
    fun onlyListedNetworksAreTrusted() {
        assertTrue(policy(networks = listOf("Home", "Office"), current = "Office").isCurrentNetworkTrusted())
        assertFalse(policy(networks = listOf("Home", "Office"), current = "Cafe").isCurrentNetworkTrusted())
    }

    @Test
    fun noNetworkIsTrustedWithAnEmptyListOrAnUnknownNetwork() {
        assertFalse(policy(current = "Home").isCurrentNetworkTrusted())
        assertFalse(policy(networks = listOf("Home"), current = null).isCurrentNetworkTrusted())
    }
}
