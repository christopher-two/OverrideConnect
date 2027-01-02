/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.link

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
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunCommandFromLinkUseCase

class CommandLinkViewModel(
    deviceId: String,
    commandKey: String,
    runCommandFromLink: RunCommandFromLinkUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CommandLinkState())
    val state: StateFlow<CommandLinkState> = _state.asStateFlow()

    private val _events = Channel<CommandLinkEvent>(Channel.BUFFERED)
    val events: Flow<CommandLinkEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = runCommandFromLink(deviceId, commandKey)) {
                CommandLinkResult.Done -> _events.send(CommandLinkEvent.CommandSent)
                else -> _state.update { it.copy(failure = result) }
            }
        }
    }
}
