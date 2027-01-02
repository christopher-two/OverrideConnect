/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.kde.kdeconnect.feature.customdevices.hosts

@OptIn(ExperimentalCoroutinesApi::class)
class CustomDevicesRepositoryImplTest {

    private val preferences = MockSharedPreference()
    private val repository = CustomDevicesRepositoryImpl(preferences)

    /** Pins the stored format, so updating the app keeps the devices the user already added. */
    @Test
    fun readsWhatPreviousVersionsStored() {
        assertEquals(emptyList<DeviceHost>(), repository.getHosts())
        preferences.edit().putString("device_list_preference", "pc.local,192.168.1.1,not valid,,pc.local").apply()
        assertEquals(hosts("192.168.1.1", "pc.local"), repository.getHosts())
    }

    @Test
    fun storesTheSameFormat() {
        repository.setHosts(hosts("pc.local", "192.168.1.1"))
        assertEquals("192.168.1.1,pc.local", preferences.getString("device_list_preference", null))
        repository.setHosts(emptyList())
        assertEquals(emptyList<DeviceHost>(), repository.getHosts())
    }

    @Test
    fun emitsTheCurrentHostsAndEveryChange() = runTest {
        repository.setHosts(hosts("a"))
        val emitted = mutableListOf<List<DeviceHost>>()
        val collection = launch(UnconfinedTestDispatcher(testScheduler)) { repository.observeHosts().toList(emitted) }
        repository.setHosts(hosts("a", "b"))
        preferences.edit().putString("other_preference", "x").apply()
        preferences.edit().clear().apply()
        collection.cancel()
        repository.setHosts(hosts("c"))
        assertEquals(listOf(hosts("a"), hosts("a", "b"), emptyList()), emitted)
    }
}
