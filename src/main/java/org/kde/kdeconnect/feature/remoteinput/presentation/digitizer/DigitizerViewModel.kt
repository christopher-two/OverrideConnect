/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer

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
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.DrawUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.EndDrawingSessionUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveDrawingTabletUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.StartDrawingSessionUseCase

class DigitizerViewModel(
    private val deviceId: String,
    observeDrawingTablet: ObserveDrawingTabletUseCase,
    private val startDrawingSession: StartDrawingSessionUseCase,
    private val endDrawingSession: EndDrawingSessionUseCase,
    private val draw: DrawUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DigitizerState())
    val state: StateFlow<DigitizerState> = _state.asStateFlow()

    private val _events = Channel<DigitizerEvent>(Channel.BUFFERED)
    val events: Flow<DigitizerEvent> = _events.receiveAsFlow()

    private var isStarted = false
    private var padSize: Pair<Int, Int>? = null

    /** The size that the other device was told, while there is a session. */
    private var sessionSize: Pair<Int, Int>? = null

    init {
        observeDrawingTablet(deviceId)
            .onEach { tablet ->
                if (tablet == null) _events.send(DigitizerEvent.Close) else _state.update { it.copy(tablet = tablet) }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: DigitizerAction) {
        when (action) {
            DigitizerAction.ScreenStarted -> {
                isStarted = true
                updateSession()
            }
            DigitizerAction.ScreenStopped -> {
                isStarted = false
                updateSession()
            }
            is DigitizerAction.PadResized -> {
                padSize = (action.width to action.height).takeIf { action.width > 0 && action.height > 0 }
                updateSession()
            }
            is DigitizerAction.Draw -> draw(deviceId, action.event)
            DigitizerAction.EnterFullscreen -> _state.update { it.copy(isFullscreen = true) }
            DigitizerAction.ExitFullscreen -> _state.update { it.copy(isFullscreen = false) }
        }
    }

    private fun updateSession() {
        val size = padSize.takeIf { isStarted }
        if (size == sessionSize) return
        if (sessionSize != null) endDrawingSession(deviceId)
        size?.let { (width, height) -> startDrawingSession(deviceId, width, height) }
        sessionSize = size
    }
}
