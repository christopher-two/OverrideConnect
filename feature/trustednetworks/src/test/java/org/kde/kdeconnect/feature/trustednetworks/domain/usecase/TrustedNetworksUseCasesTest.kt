/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.usecase

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.trustednetworks.FakeTrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.FakeWifiNetworkRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.model.SetAnyNetworkTrustedResult
import org.kde.kdeconnect.feature.trustednetworks.domain.policy.TrustedNetworksPolicy

class TrustedNetworksUseCasesTest {

    private val trusted = FakeTrustedNetworksRepository(anyNetworkTrusted = false, networks = listOf("Home"))
    private val wifi = FakeWifiNetworkRepository(current = "Cafe")

    private fun TestScope.dispatchers() = StandardTestDispatcher(testScheduler).let { AppDispatchers(main = it, io = it) }

    private fun TestScope.getTrustedNetworks() =
        GetTrustedNetworksUseCase(trusted, wifi, TrustedNetworksPolicy(trusted, wifi), dispatchers())

    @Test
    fun currentNetworkCanBeAddedOnlyIfItMakesADifference() = runTest {
        val get = getTrustedNetworks()
        assertEquals("Cafe", get().addableNetwork)
        wifi.current = "Home"
        assertNull(get().addableNetwork)
        wifi.current = "Cafe"
        trusted.setAnyNetworkTrusted(true)
        assertNull(get().addableNetwork)
    }

    @Test
    fun addingKeepsTheOrderAndIgnoresDuplicates() = runTest {
        val add = AddTrustedNetworkUseCase(trusted, dispatchers())
        add("Cafe")
        add("Home")
        assertEquals(listOf("Home", "Cafe"), trusted.getNetworks())
    }

    @Test
    fun removingAnUnknownNetworkChangesNothing() = runTest {
        val remove = RemoveTrustedNetworkUseCase(trusted, dispatchers())
        remove("Cafe")
        assertEquals(listOf("Home"), trusted.getNetworks())
        remove("Home")
        assertEquals(emptyList<String>(), trusted.getNetworks())
    }

    @Test
    fun trustingAnyNetworkIsSavedOnlyWithThePermission() = runTest {
        trusted.setAnyNetworkTrusted(true)
        val set = SetAnyNetworkTrustedUseCase(trusted, wifi, dispatchers())
        wifi.canIdentify = false
        assertEquals(SetAnyNetworkTrustedResult.LocationPermissionRequired, set(false))
        assertTrue(trusted.isAnyNetworkTrusted())
        wifi.canIdentify = true
        assertEquals(SetAnyNetworkTrustedResult.Saved, set(false))
        assertFalse(trusted.isAnyNetworkTrusted())
    }
}
