/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.data.repository

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary
import org.kde.kdeconnect.plugins.battery.BatteryPlugin
import org.kde.kdeconnect.plugins.battery.DeviceBatteryInfo
import org.kde.kdeconnect.plugins.share.SharePlugin

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceSummaryRepositoryImplTest {

    private val laptop = FakeDevice("laptop", isPaired = true).apply { isConnected.value = true }
    private val deviceRepository = FakeDeviceRepository(laptop)
    private val lists = mutableListOf<List<DeviceSummary>>()

    private fun TestScope.collectLists() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        DeviceSummaryRepositoryImpl(deviceRepository).observeDevices().collect { lists += it }
    }

    private fun battery(percent: Int): BatteryPlugin = mockk {
        every { pluginKey } returns "BatteryPlugin"
        every { remoteBatteryInfo } returns DeviceBatteryInfo(percent, isCharging = false, thresholdEvent = 0)
    }

    @Test
    fun tellsWhatThePluginsKnow() = runTest {
        collectLists()
        assertNull(lists.last().single().batteryPercent)
        laptop.setPlugins(battery(50), mockk<SharePlugin> { every { pluginKey } returns "SharePlugin" })
        val summary = lists.last().single()
        assertEquals(50, summary.batteryPercent)
        assertTrue(summary.canReceiveFiles)
        assertFalse(summary.canControlMedia)
    }

    @Test
    fun saysNothingWhenNothingChanged() = runTest {
        collectLists()
        laptop.notifyPluginsChanged()
        assertEquals(1, lists.size)
    }

    @Test
    fun leavesOutWhatIsOldWhileOutOfReach() = runTest {
        laptop.setPlugins(battery(50))
        laptop.isConnected.value = false
        collectLists()
        assertNull(lists.last().single().batteryPercent)
    }

    @Test
    fun followsTheDevicesThatCome() = runTest {
        collectLists()
        val phone = FakeDevice("phone", isPaired = true).apply { isConnected.value = true }
        deviceRepository.setDevices(laptop, phone)
        phone.setPlugins(battery(20))
        assertEquals(listOf(null, 20), lists.last().map { it.batteryPercent })
        deviceRepository.setDevices(phone)
        assertTrue(laptop.pluginsChangedListeners.isEmpty())
    }
}
