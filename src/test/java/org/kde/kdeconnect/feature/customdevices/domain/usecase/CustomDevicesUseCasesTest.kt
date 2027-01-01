/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.domain.usecase

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.customdevices.FakeCustomDevicesRepository
import org.kde.kdeconnect.feature.customdevices.domain.model.HostError
import org.kde.kdeconnect.feature.customdevices.host
import org.kde.kdeconnect.feature.customdevices.hosts

class CustomDevicesUseCasesTest {

    private val devices = FakeCustomDevicesRepository("laptop.local", "192.168.1.1")

    private fun TestScope.dispatchers() = StandardTestDispatcher(testScheduler).let { AppDispatchers(main = it, io = it) }

    @Test
    fun savesHostNamesAndAddresses() = runTest {
        val save = SaveCustomHostUseCase(FakeCustomDevicesRepository(), dispatchers())
        listOf("pc", "my-pc_2.local", "10.0.0.1", "fe80::1%wlan0", "  padded  ").forEach { assertNull(it, save(it)) }
    }

    @Test
    fun rejectsInvalidAndRepeatedHosts() = runTest {
        val save = SaveCustomHostUseCase(devices, dispatchers())
        listOf("", "   ", "two words", "a,b", "http://pc").forEach { assertEquals(it, HostError.Invalid, save(it)) }
        assertEquals(HostError.Duplicate, save(" laptop.local "))
        assertEquals(hosts("laptop.local", "192.168.1.1"), devices.getHosts())
    }

    @Test
    fun editingReplacesTheHost() = runTest {
        val save = SaveCustomHostUseCase(devices, dispatchers())
        assertEquals(HostError.Duplicate, save("192.168.1.1", replacing = host("laptop.local")))
        assertNull(save("laptop.local", replacing = host("laptop.local")))
        assertNull(save("desktop.local", replacing = host("laptop.local")))
        assertEquals(hosts("192.168.1.1", "desktop.local"), devices.getHosts())
    }

    @Test
    fun removingTellsWhetherTheHostWasListed() = runTest {
        val remove = RemoveCustomHostUseCase(devices, dispatchers())
        assertTrue(remove(host("laptop.local")))
        assertFalse(remove(host("laptop.local")))
        assertEquals(hosts("192.168.1.1"), devices.getHosts())
    }
}
