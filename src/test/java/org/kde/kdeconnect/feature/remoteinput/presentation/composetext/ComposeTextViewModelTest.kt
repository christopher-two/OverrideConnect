/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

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
import org.kde.kdeconnect.feature.remoteinput.FakeRemoteInputRepository
import org.kde.kdeconnect.feature.remoteinput.FakeTextDraftRepository
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTouchpadUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SaveTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class ComposeTextViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val touchpad = Touchpad(DeviceStatus("Laptop", isReachable = true), true, TouchpadSettings())
    private val repository = FakeRemoteInputRepository(touchpad)
    private val drafts = FakeTextDraftRepository("unfinished")

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): ComposeTextViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return ComposeTextViewModel(
            "a",
            ObserveTouchpadUseCase(repository, dispatchers),
            GetTextDraftUseCase(drafts, dispatchers),
            SaveTextDraftUseCase(drafts),
            SendRemoteInputUseCase(repository),
        )
    }

    @Test
    fun goesOnWithTheDraft() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals("unfinished", viewModel.state.value.text)
        viewModel.onAction(ComposeTextAction.ChangeText("unfinished text"))
        viewModel.onAction(ComposeTextAction.ScreenStopped)
        assertEquals("unfinished text", drafts.saved)
    }

    @Test
    fun sendsTheTextAndStartsAgain() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(ComposeTextAction.Send)
        assertEquals(listOf<RemoteInput>(RemoteInput.TypeText("unfinished")), repository.sent)
        assertEquals("", viewModel.state.value.text)
    }

    @Test
    fun keepsTheTextIfTheDeviceIsAway() = runTest(dispatcher) {
        repository.touchpad.value = touchpad.copy(device = DeviceStatus("Laptop", isReachable = false))
        val viewModel = viewModel()
        viewModel.onAction(ComposeTextAction.Send)
        assertEquals(ComposeTextEvent.DeviceNotReachable, viewModel.events.first())
        assertEquals("unfinished", viewModel.state.value.text)
        assertTrue(repository.sent.isEmpty())
    }
}
