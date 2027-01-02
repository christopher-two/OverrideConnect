/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen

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
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTvRemoteUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

class BigscreenViewModel(
    private val deviceId: String,
    observeTvRemote: ObserveTvRemoteUseCase,
    private val sendRemoteInput: SendRemoteInputUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BigscreenState())
    val state: StateFlow<BigscreenState> = _state.asStateFlow()

    private val _events = Channel<BigscreenEvent>(Channel.BUFFERED)
    val events: Flow<BigscreenEvent> = _events.receiveAsFlow()

    init {
        observeTvRemote(deviceId)
            .onEach { remote ->
                if (remote == null) _events.send(BigscreenEvent.Close) else _state.update { it.copy(remote = remote) }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: BigscreenAction) {
        when (action) {
            is BigscreenAction.Press -> sendRemoteInput(deviceId, RemoteInput.Press(action.key))
            is BigscreenAction.TypeText -> sendRemoteInput(deviceId, RemoteInput.TypeText(action.text))
        }
    }
}
