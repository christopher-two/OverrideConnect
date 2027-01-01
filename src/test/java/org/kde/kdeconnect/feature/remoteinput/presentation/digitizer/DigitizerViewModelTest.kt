/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.feature.remoteinput.FakeDrawingTabletRepository
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawButtonCorner
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.DrawUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.EndDrawingSessionUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveDrawingTabletUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.StartDrawingSessionUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class DigitizerViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository =
        FakeDrawingTabletRepository(DrawingTablet(DeviceStatus("Laptop", isReachable = true), DrawButtonCorner.TopEnd))

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() = DigitizerViewModel(
        "a",
        ObserveDrawingTabletUseCase(repository, testDispatchers(dispatcher)),
        StartDrawingSessionUseCase(repository),
        EndDrawingSessionUseCase(repository),
        DrawUseCase(repository),
    )

    @Test
    fun tellsTheSizeOfThePadWhileItIsOnScreen() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DigitizerAction.ScreenStarted)
        viewModel.onAction(DigitizerAction.PadResized(0, 0))
        viewModel.onAction(DigitizerAction.PadResized(100, 200))
        viewModel.onAction(DigitizerAction.PadResized(100, 200))
        viewModel.onAction(DigitizerAction.PadResized(200, 100))
        viewModel.onAction(DigitizerAction.ScreenStopped)
        viewModel.onAction(DigitizerAction.ScreenStarted)
        assertEquals(listOf("start 100 x 200", "end", "start 200 x 100", "end", "start 200 x 100"), repository.calls)
    }

    @Test
    fun entersAndLeavesFullscreen() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DigitizerAction.EnterFullscreen)
        assertTrue(viewModel.state.value.isFullscreen)
        viewModel.onAction(DigitizerAction.ExitFullscreen)
        assertFalse(viewModel.state.value.isFullscreen)
    }

    @Test
    fun closesIfTheDeviceIsGone() = runTest(dispatcher) {
        repository.tablet.value = null
        assertEquals(DigitizerEvent.Close, viewModel().events.first())
    }
}
