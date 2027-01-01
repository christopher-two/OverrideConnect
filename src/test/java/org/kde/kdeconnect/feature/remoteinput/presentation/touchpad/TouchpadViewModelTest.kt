/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.sensors.AngularVelocity
import org.kde.kdeconnect.core.sensors.FakeGyroscope
import org.kde.kdeconnect.feature.remoteinput.FakeRemoteInputRepository
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.MoveWithGyroscopeUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTouchpadUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class TouchpadViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val touchpad = Touchpad(
        device = DeviceStatus("Laptop", isReachable = true),
        isKeyboardSupported = true,
        settings = TouchpadSettings(movesWithGyroscope = true),
    )
    private val repository = FakeRemoteInputRepository(touchpad)
    private val gyroscope = FakeGyroscope()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): TouchpadViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return TouchpadViewModel(
            "a",
            ObserveTouchpadUseCase(repository, dispatchers),
            SendRemoteInputUseCase(repository),
            MoveWithGyroscopeUseCase(gyroscope, repository, dispatchers),
        )
    }

    private suspend fun turnPhone() = gyroscope.velocities.emit(AngularVelocity(x = 0f, y = 0f, z = -1f))

    @Test
    fun sendsWhatTheFingersDo() = runTest(dispatcher) {
        viewModel().onAction(TouchpadAction.Send(RemoteInput.Click(MouseButton.Left)))
        assertEquals(listOf(RemoteInput.Click(MouseButton.Left)), repository.sent)
    }

    @Test
    fun theGyroscopeMovesThePointerOnlyOnScreenAndWithoutFingers() = runTest(dispatcher) {
        val viewModel = viewModel()
        turnPhone()
        assertTrue(repository.sent.isEmpty())

        viewModel.onAction(TouchpadAction.ScreenResumed)
        turnPhone()
        assertEquals(listOf(RemoteInput.Move(70f, 0f)), repository.sent)

        viewModel.onAction(TouchpadAction.SetPointerTaken(true))
        turnPhone()
        viewModel.onAction(TouchpadAction.SetPointerTaken(false))
        viewModel.onAction(TouchpadAction.ScreenPaused)
        turnPhone()
        assertEquals(1, repository.sent.size)
    }

    @Test
    fun ignoresTheTremorOfTheHand() = runTest(dispatcher) {
        viewModel().onAction(TouchpadAction.ScreenResumed)
        gyroscope.velocities.emit(AngularVelocity(x = 0.003f, y = 0f, z = 0.003f))
        assertTrue(repository.sent.isEmpty())
    }

    @Test
    fun leavesTheGyroscopeAloneIfItIsOff() = runTest(dispatcher) {
        repository.touchpad.value = touchpad.copy(settings = TouchpadSettings())
        viewModel().onAction(TouchpadAction.ScreenResumed)
        turnPhone()
        assertTrue(repository.sent.isEmpty())
    }

    @Test
    fun closesIfTheDeviceIsGone() = runTest(dispatcher) {
        repository.touchpad.value = null
        assertEquals(TouchpadEvent.Close, viewModel().events.first())
    }
}
