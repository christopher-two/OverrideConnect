/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.outputs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveAudioOutputsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SendAudioOutputCommandUseCase

class AudioOutputsViewModel(
    private val deviceId: String,
    observeAudioOutputs: ObserveAudioOutputsUseCase,
    private val sendAudioOutputCommand: SendAudioOutputCommandUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AudioOutputsState())
    val state: StateFlow<AudioOutputsState> = _state.asStateFlow()

    init {
        observeAudioOutputs(deviceId)
            .onEach { outputs -> _state.update { it.copy(outputs = outputs.orEmpty()) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: AudioOutputsAction) {
        when (action) {
            is AudioOutputsAction.Send -> sendAudioOutputCommand(deviceId, action.outputId, action.command)
        }
    }
}
