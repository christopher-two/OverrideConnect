/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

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
import org.kde.kdeconnect.core.device.DeviceType
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.connection.FakeDeviceConnections
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.feature.remoteinput.FakeKeystrokeRepository
import org.kde.kdeconnect.feature.remoteinput.FakeRemoteInputRepository
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeSettings
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetKeystrokeSettingsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveKeystrokeTargetsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class SendKeystrokesViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val laptop = KeystrokeTarget("a", "Laptop", DeviceType.LAPTOP)
    private val desktop = KeystrokeTarget("b", "Desktop", DeviceType.DESKTOP)
    private val repository = FakeRemoteInputRepository()
    private var settings = KeystrokeSettings(isEnabled = true, sendsSafeTextAtOnce = true)
    private var targets = listOf(laptop)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(text: String): SendKeystrokesViewModel {
        val dispatchers = testDispatchers(dispatcher)
        val keystrokes = FakeKeystrokeRepository(settings, targets)
        return SendKeystrokesViewModel(
            text,
            GetKeystrokeSettingsUseCase(keystrokes, dispatchers),
            ObserveKeystrokeTargetsUseCase(keystrokes, dispatchers),
            SendRemoteInputUseCase(repository),
            RefreshConnectionsUseCase(FakeDeviceConnections(), dispatchers),
        )
    }

    @Test
    fun sendsACodeToTheOnlyDeviceAtOnce() = runTest(dispatcher) {
        assertEquals(SendKeystrokesEvent.Sent("123456", "Laptop"), viewModel("123456").events.first())
        assertEquals(listOf<RemoteInput>(RemoteInput.TypeText("123456")), repository.sent)
    }

    @Test
    fun asksBeforeSendingAnythingElse() = runTest(dispatcher) {
        viewModel("rm -rf /")
        targets = listOf(laptop, desktop)
        viewModel("123456")
        targets = listOf(laptop)
        settings = settings.copy(sendsSafeTextAtOnce = false)
        viewModel("123456")
        assertTrue(repository.sent.isEmpty())
    }

    @Test
    fun sendsTheEditedTextToTheChosenDevice() = runTest(dispatcher) {
        targets = listOf(laptop, desktop)
        val viewModel = viewModel("hello")
        viewModel.onAction(SendKeystrokesAction.ChangeText(" hello you "))
        viewModel.onAction(SendKeystrokesAction.Send(desktop))
        viewModel.onAction(SendKeystrokesAction.Send(laptop))
        assertEquals(SendKeystrokesEvent.Sent("hello you", "Desktop"), viewModel.events.first())
        assertEquals(listOf<RemoteInput>(RemoteInput.TypeText("hello you")), repository.sent)
    }

    @Test
    fun respectsThatItIsTurnedOff() = runTest(dispatcher) {
        settings = settings.copy(isEnabled = false)
        assertEquals(SendKeystrokesEvent.NotAllowed, viewModel("123456").events.first())
        assertTrue(repository.sent.isEmpty())
    }
}
