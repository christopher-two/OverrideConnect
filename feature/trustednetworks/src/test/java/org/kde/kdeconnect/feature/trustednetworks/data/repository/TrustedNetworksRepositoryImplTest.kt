/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.MockSharedPreference

class TrustedNetworksRepositoryImplTest {

    private val preferences = MockSharedPreference()
    private val repository = TrustedNetworksRepositoryImpl(preferences)

    @Test
    fun anyNetworkIsTrustedUntilTheUserChanges() {
        assertTrue(repository.isAnyNetworkTrusted())
        assertEquals(emptyList<String>(), repository.getNetworks())
        repository.setAnyNetworkTrusted(false)
        assertFalse(repository.isAnyNetworkTrusted())
    }

    /** Pins the stored format, so updating the app keeps the networks the user already trusted. */
    @Test
    fun readsWhatPreviousVersionsStored() {
        preferences.edit()
            .putBoolean("trust_all_network_preference", false)
            .putString("trusted_network_preference", "\"Home\"\u0000\"Office, 2nd floor\"")
            .apply()
        assertFalse(repository.isAnyNetworkTrusted())
        assertEquals(listOf("\"Home\"", "\"Office, 2nd floor\""), repository.getNetworks())
    }

    @Test
    fun storesTheSameFormat() {
        repository.setNetworks(listOf("Home", "Office"))
        assertEquals("Home\u0000Office", preferences.getString("trusted_network_preference", null))
        repository.setNetworks(emptyList())
        assertEquals(emptyList<String>(), repository.getNetworks())
    }
}
