/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.text.SafeTextChecker
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetKeystrokeSettingsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveKeystrokeTargetsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

class SendKeystrokesViewModel(
    private val receivedText: String,
    private val getKeystrokeSettings: GetKeystrokeSettingsUseCase,
    private val observeKeystrokeTargets: ObserveKeystrokeTargetsUseCase,
    private val sendRemoteInput: SendRemoteInputUseCase,
    private val refreshConnections: RefreshConnectionsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SendKeystrokesState(text = receivedText))
    val state: StateFlow<SendKeystrokesState> = _state.asStateFlow()

    private val _events = Channel<SendKeystrokesEvent>(Channel.BUFFERED)
    val events: Flow<SendKeystrokesEvent> = _events.receiveAsFlow()

    private var isSent = false

    init {
        viewModelScope.launch {
            val settings = getKeystrokeSettings()
            if (settings.isEnabled) {
                followTargets(sendsAtOnce = settings.sendsSafeTextAtOnce && safeTextChecker.isSafe(receivedText))
            } else {
                _events.send(SendKeystrokesEvent.NotAllowed)
            }
        }
    }

    fun onAction(action: SendKeystrokesAction) {
        when (action) {
            SendKeystrokesAction.ScreenStarted -> viewModelScope.launch { refreshConnections() }
            is SendKeystrokesAction.ChangeText -> _state.update { it.copy(text = action.text) }
            is SendKeystrokesAction.Send -> send(action.target)
        }
    }

    private suspend fun followTargets(sendsAtOnce: Boolean) = observeKeystrokeTargets().collect { targets ->
        _state.update { it.copy(targets = targets) }
        // With more than one, or once the text is edited, it's up to the user
        if (sendsAtOnce && _state.value.text == receivedText) targets.singleOrNull()?.let(::send)
    }

    private fun send(target: KeystrokeTarget) {
        if (isSent) return
        isSent = true
        val text = _state.value.text.trim()
        if (text.isNotEmpty()) sendRemoteInput(target.id, RemoteInput.TypeText(text))
        viewModelScope.launch { _events.send(SendKeystrokesEvent.Sent(text, target.name)) }
    }

    private companion object {
        /** Short PINs and codes. Anything else could make the other device do something. */
        val safeTextChecker = SafeTextChecker(safeChars = "1234567890", maxLength = 8)
    }
}
