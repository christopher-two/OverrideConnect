/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.MoveWithGyroscopeUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTouchpadUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

class TouchpadViewModel(
    private val deviceId: String,
    observeTouchpad: ObserveTouchpadUseCase,
    private val sendRemoteInput: SendRemoteInputUseCase,
    private val moveWithGyroscope: MoveWithGyroscopeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TouchpadState())
    val state: StateFlow<TouchpadState> = _state.asStateFlow()

    private val _events = Channel<TouchpadEvent>(Channel.BUFFERED)
    val events: Flow<TouchpadEvent> = _events.receiveAsFlow()

    private val isResumed = MutableStateFlow(false)
    private val isPointerTaken = MutableStateFlow(false)

    init {
        observeTouchpad(deviceId)
            .onEach { touchpad ->
                if (touchpad == null) _events.send(TouchpadEvent.Close) else _state.update { it.copy(touchpad = touchpad) }
            }
            .launchIn(viewModelScope)
        followGyroscope()
    }

    fun onAction(action: TouchpadAction) {
        when (action) {
            TouchpadAction.ScreenResumed -> isResumed.value = true
            TouchpadAction.ScreenPaused -> isResumed.value = false
            is TouchpadAction.Send -> sendRemoteInput(deviceId, action.input)
            is TouchpadAction.SetPointerTaken -> isPointerTaken.value = action.isTaken
        }
    }

    private fun followGyroscope() {
        val sensitivity = _state.map { it.touchpad?.settings }.map { settings ->
            settings?.gyroscopeSensitivity?.takeIf { settings.movesWithGyroscope }
        }
        viewModelScope.launch {
            combine(sensitivity, isResumed, isPointerTaken) { sensitivity, isResumed, isPointerTaken ->
                sensitivity.takeIf { isResumed && !isPointerTaken }
            }.distinctUntilChanged().collectLatest { activeSensitivity ->
                if (activeSensitivity != null) moveWithGyroscope(deviceId, activeSensitivity)
            }
        }
    }
}
