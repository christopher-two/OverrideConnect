/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.testTimeSource
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.sensors.AngularVelocity
import org.kde.kdeconnect.core.sensors.FakeGyroscope
import org.kde.kdeconnect.feature.presenter.FakePresenterRepository
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.domain.usecase.CanPointUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.ObservePresentationUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PointWithGyroscopeUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PressPresenterKeyUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class PresenterViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakePresenterRepository(
        Presentation(DeviceStatus("Laptop", isReachable = true), usesVolumeKeys = true, pointerSensitivity = 50)
    )
    private val gyroscope = FakeGyroscope()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): PresenterViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return PresenterViewModel(
            "a",
            ObservePresentationUseCase(repository, dispatchers),
            PressPresenterKeyUseCase(repository),
            PointWithGyroscopeUseCase(gyroscope, repository, dispatchers),
            CanPointUseCase(gyroscope, dispatchers),
            testTimeSource,
        )
    }

    @Test
    fun pressesTheKeys() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(PresenterAction.Press(PresenterKey.NextSlide))
        viewModel.onAction(PresenterAction.Press(PresenterKey.Exit))
        assertEquals(listOf(PresenterKey.NextSlide, PresenterKey.Exit), repository.pressed)
    }

    @Test
    fun pointsOnlyWhileItIsHeld() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.canPoint)
        viewModel.onAction(PresenterAction.StartPointing)
        gyroscope.velocities.emit(AngularVelocity(x = 1f, y = 5f, z = -2f))
        viewModel.onAction(PresenterAction.StopPointing)
        gyroscope.velocities.emit(AngularVelocity(x = 1f, y = 1f, z = 1f))
        val (dx, dy) = repository.moves.single()
        assertEquals(0.072f, dx, 0.0001f)
        assertEquals(-0.036f, dy, 0.0001f)
        assertEquals(1, repository.timesHidden)
    }

    @Test
    fun countsTheTimeItIsRunning() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertNull(viewModel.state.value.timer)
        viewModel.onAction(PresenterAction.ShowTimer)
        viewModel.onAction(PresenterAction.ToggleTimer)
        advanceTimeBy(5_100)
        viewModel.onAction(PresenterAction.ToggleTimer)
        assertEquals(TimerState(isRunning = false, elapsedSeconds = 5), viewModel.state.value.timer)
        advanceTimeBy(60_000)
        viewModel.onAction(PresenterAction.ToggleTimer)
        advanceTimeBy(2_100)
        assertEquals(TimerState(isRunning = true, elapsedSeconds = 7), viewModel.state.value.timer)
        viewModel.onAction(PresenterAction.ResetTimer)
        assertEquals(TimerState(), viewModel.state.value.timer)
        viewModel.onAction(PresenterAction.HideTimer)
        assertNull(viewModel.state.value.timer)
    }

    @Test
    fun closesIfTheDeviceIsGone() = runTest(dispatcher) {
        repository.presentation.value = null
        assertEquals(PresenterEvent.Close, viewModel().events.first())
    }
}
