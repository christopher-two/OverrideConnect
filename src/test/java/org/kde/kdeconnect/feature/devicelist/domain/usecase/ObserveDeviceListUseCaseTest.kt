/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.devicelist.FakeDeviceSummaryRepository
import org.kde.kdeconnect.feature.devicelist.deviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

class ObserveDeviceListUseCaseTest {

    private suspend fun listOfDevices(vararg devices: DeviceSummary): DeviceList =
        ObserveDeviceListUseCase(FakeDeviceSummaryRepository(*devices), testDispatchers())().first()

    @Test
    fun groupsTheDevicesByWhatCanBeDoneWithThem() = runTest {
        val connected = deviceSummary("connected")
        val nearby = deviceSummary("nearby", isPaired = false)
        val remembered = deviceSummary("remembered", isReachable = false)
        val gone = deviceSummary("gone", isReachable = false, isPaired = false)
        assertEquals(
            DeviceList(listOf(connected), listOf(nearby), listOf(remembered)),
            listOfDevices(remembered, nearby, gone, connected),
        )
    }

    @Test
    fun noticesRepeatedNamesOnlyAmongTheOnesShown() = runTest {
        val laptop = deviceSummary("1", name = "Laptop")
        assertTrue(listOfDevices(laptop, deviceSummary("2", "Laptop", isPaired = false)).hasDuplicateNames)
        val gone = deviceSummary("3", "Laptop", isReachable = false, isPaired = false)
        assertFalse(listOfDevices(laptop, gone).hasDuplicateNames)
    }
}
