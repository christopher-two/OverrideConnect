/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.runcommand.domain.commandLink
import org.kde.kdeconnect.feature.runcommand.domain.usecase.CanPinCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ClearCommandOutputUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveRemoteCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.OpenCommandSetupUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.PinCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunRemoteCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.StopRemoteCommandsUseCase

class RunCommandViewModel(
    private val deviceId: String,
    observeRemoteCommands: ObserveRemoteCommandsUseCase,
    private val runRemoteCommand: RunRemoteCommandUseCase,
    private val stopRemoteCommands: StopRemoteCommandsUseCase,
    private val clearCommandOutput: ClearCommandOutputUseCase,
    private val openCommandSetup: OpenCommandSetupUseCase,
    private val pinCommand: PinCommandUseCase,
    canPinCommands: CanPinCommandsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RunCommandState())
    val state: StateFlow<RunCommandState> = _state.asStateFlow()

    private val _events = Channel<RunCommandEvent>(Channel.BUFFERED)
    val events: Flow<RunCommandEvent> = _events.receiveAsFlow()

    init {
        observeRemoteCommands(deviceId)
            .onEach { commands ->
                if (commands == null) _events.send(RunCommandEvent.Close) else _state.update { it.copy(commands = commands) }
            }
            .launchIn(viewModelScope)
        observeLongRuns()
        viewModelScope.launch {
            val canPin = canPinCommands()
            _state.update { it.copy(canPinCommands = canPin) }
        }
    }

    fun onAction(action: RunCommandAction) {
        when (action) {
            is RunCommandAction.Run -> viewModelScope.launch { runRemoteCommand(deviceId, action.command.key) }
            is RunCommandAction.CopyLink -> viewModelScope.launch {
                _events.send(RunCommandEvent.CopyToClipboard(commandLink(deviceId, action.command.key)))
            }
            is RunCommandAction.AddToHomeScreen -> viewModelScope.launch { pinCommand(deviceId, action.command) }
            RunCommandAction.Stop -> viewModelScope.launch { stopRemoteCommands(deviceId) }
            RunCommandAction.ClearOutput -> viewModelScope.launch { clearCommandOutput(deviceId) }
            RunCommandAction.AddCommand -> {
                _state.update { it.copy(isSetupExplained = true) }
                viewModelScope.launch { openCommandSetup(deviceId) }
            }
            RunCommandAction.DismissSetup -> _state.update { it.copy(isSetupExplained = false) }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeLongRuns() {
        _state.map { it.commands?.isRunning == true }
            .distinctUntilChanged()
            .transformLatest { isRunning ->
                if (isRunning) delay(LONG_RUN)
                emit(isRunning)
            }
            .onEach { canStop -> _state.update { it.copy(canStop = canStop) } }
            .launchIn(viewModelScope)
    }

    private companion object {
        val LONG_RUN = 1.seconds
    }
}
