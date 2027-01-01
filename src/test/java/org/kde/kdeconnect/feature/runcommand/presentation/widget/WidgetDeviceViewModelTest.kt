/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.widget

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.runcommand.FakeCommandWidgetRepository
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice
import org.kde.kdeconnect.feature.runcommand.domain.usecase.AssignWidgetDeviceUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveWidgetDevicesUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class WidgetDeviceViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun assignsTheChosenDevice() = runTest(dispatcher) {
        val devices = listOf(WidgetDevice("a", "Laptop"))
        val repository = FakeCommandWidgetRepository(devices)
        val dispatchers = testDispatchers(dispatcher)
        val viewModel = WidgetDeviceViewModel(
            7,
            ObserveWidgetDevicesUseCase(repository, dispatchers),
            AssignWidgetDeviceUseCase(repository, dispatchers),
        )
        assertEquals(devices, viewModel.state.value.devices)
        viewModel.onAction(WidgetDeviceAction.ChooseDevice("a"))
        assertEquals(WidgetDeviceEvent.DeviceAssigned, viewModel.events.first())
        assertEquals(mapOf(7 to "a"), repository.assigned)
    }
}
