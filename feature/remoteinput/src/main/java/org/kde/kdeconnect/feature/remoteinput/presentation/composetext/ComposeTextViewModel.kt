/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTouchpadUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SaveTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

class ComposeTextViewModel(
    private val deviceId: String,
    observeTouchpad: ObserveTouchpadUseCase,
    getTextDraft: GetTextDraftUseCase,
    private val saveTextDraft: SaveTextDraftUseCase,
    private val sendRemoteInput: SendRemoteInputUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ComposeTextState())
    val state: StateFlow<ComposeTextState> = _state.asStateFlow()

    private val _events = Channel<ComposeTextEvent>(Channel.BUFFERED)
    val events: Flow<ComposeTextEvent> = _events.receiveAsFlow()

    init {
        observeTouchpad(deviceId)
            .onEach { touchpad ->
                if (touchpad == null) {
                    _events.send(ComposeTextEvent.Close)
                } else {
                    _state.update { it.copy(device = touchpad.device) }
                }
            }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            val draft = getTextDraft()
            _state.update { if (it.text.isEmpty()) it.copy(text = draft) else it }
        }
    }

    fun onAction(action: ComposeTextAction) {
        when (action) {
            is ComposeTextAction.ChangeText -> _state.update { it.copy(text = action.text) }
            ComposeTextAction.Clear -> _state.update { it.copy(text = "") }
            ComposeTextAction.Send -> send()
            ComposeTextAction.ScreenStopped -> saveTextDraft(_state.value.text)
        }
    }

    private fun send() {
        if (_state.value.device?.isReachable == true) {
            sendRemoteInput(deviceId, RemoteInput.TypeText(_state.value.text))
            _state.update { it.copy(text = "") }
        } else {
            // The text stays, to be sent when the device is back
            viewModelScope.launch { _events.send(ComposeTextEvent.DeviceNotReachable) }
        }
    }
}
