/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import org.kde.kdeconnect.feature.runcommand.FakeCommandShortcutRepository
import org.kde.kdeconnect.feature.runcommand.FakeRunCommandRepository
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands
import org.kde.kdeconnect.feature.runcommand.domain.usecase.CanPinCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ClearCommandOutputUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveRemoteCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.OpenCommandSetupUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.PinCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunRemoteCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.StopRemoteCommandsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class RunCommandViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val lock = RemoteCommand("1", "Lock", "loginctl lock-session")
    private val commands = RemoteCommands(
        device = DeviceStatus("Laptop", isReachable = true),
        commands = listOf(lock),
        canAddCommand = true,
        output = emptyList(),
        isRunning = false,
    )
    private val repository = FakeRunCommandRepository(commands)
    private val shortcuts = FakeCommandShortcutRepository()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): RunCommandViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return RunCommandViewModel(
            "a",
            ObserveRemoteCommandsUseCase(repository, dispatchers),
            RunRemoteCommandUseCase(repository, dispatchers),
            StopRemoteCommandsUseCase(repository, dispatchers),
            ClearCommandOutputUseCase(repository, dispatchers),
            OpenCommandSetupUseCase(repository, dispatchers),
            PinCommandUseCase(shortcuts, dispatchers),
            CanPinCommandsUseCase(shortcuts, dispatchers),
        )
    }

    @Test
    fun followsTheCommands() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(commands, viewModel.state.value.commands)
        assertTrue(viewModel.state.value.canPinCommands)
        val changed = commands.copy(commands = emptyList())
        repository.commands.value = changed
        assertEquals(changed, viewModel.state.value.commands)
    }

    @Test
    fun doesWhatItIsAsked() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(RunCommandAction.Run(lock))
        viewModel.onAction(RunCommandAction.Stop)
        viewModel.onAction(RunCommandAction.ClearOutput)
        viewModel.onAction(RunCommandAction.AddToHomeScreen(lock))
        assertEquals(listOf("run 1", "stop", "clear"), repository.calls)
        assertEquals(listOf(lock), shortcuts.pinned)
    }

    @Test
    fun copiesTheLinkOfTheCommand() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(RunCommandAction.CopyLink(lock))
        assertEquals(RunCommandEvent.CopyToClipboard("kdeconnect://runcommand/a/1"), viewModel.events.first())
    }

    @Test
    fun explainsWhereTheCommandIsAdded() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(RunCommandAction.AddCommand)
        assertEquals(listOf("setup"), repository.calls)
        assertTrue(viewModel.state.value.isSetupExplained)
        viewModel.onAction(RunCommandAction.DismissSetup)
        assertFalse(viewModel.state.value.isSetupExplained)
    }

    @Test
    fun offersToStopOnlyWhatTakesLong() = runTest(dispatcher) {
        val viewModel = viewModel()
        repository.commands.value = commands.copy(isRunning = true)
        advanceTimeBy(900)
        assertFalse(viewModel.state.value.canStop)
        advanceTimeBy(200)
        assertTrue(viewModel.state.value.canStop)
        repository.commands.value = commands
        assertFalse(viewModel.state.value.canStop)
    }

    @Test
    fun closesIfTheDeviceCannotRunCommands() = runTest(dispatcher) {
        repository.commands.value = null
        assertEquals(RunCommandEvent.Close, viewModel().events.first())
    }
}
