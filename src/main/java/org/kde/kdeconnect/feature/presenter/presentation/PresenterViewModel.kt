/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.presenter.domain.usecase.CanPointUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.ObservePresentationUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PointWithGyroscopeUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PressPresenterKeyUseCase

class PresenterViewModel(
    private val deviceId: String,
    observePresentation: ObservePresentationUseCase,
    private val pressPresenterKey: PressPresenterKeyUseCase,
    private val pointWithGyroscope: PointWithGyroscopeUseCase,
    canPoint: CanPointUseCase,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val _state = MutableStateFlow(PresenterState())
    val state: StateFlow<PresenterState> = _state.asStateFlow()

    private val _events = Channel<PresenterEvent>(Channel.BUFFERED)
    val events: Flow<PresenterEvent> = _events.receiveAsFlow()

    private var pointing: Job? = null
    private var counting: Job? = null

    /** Null while the timer is stopped. */
    private var startedAt: TimeMark? = null

    /** What the timer had counted when it was last stopped. */
    private var elapsed: Duration = Duration.ZERO

    init {
        observePresentation(deviceId)
            .onEach { presentation ->
                if (presentation == null) {
                    _events.send(PresenterEvent.Close)
                } else {
                    _state.update { it.copy(presentation = presentation) }
                }
            }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            val hasGyroscope = canPoint()
            _state.update { it.copy(canPoint = hasGyroscope) }
        }
    }

    fun onAction(action: PresenterAction) {
        when (action) {
            is PresenterAction.Press -> pressPresenterKey(deviceId, action.key)
            PresenterAction.StartPointing -> startPointing()
            PresenterAction.StopPointing -> pointing?.cancel()
            PresenterAction.ShowZoom -> _state.update { it.copy(isZoomVisible = true) }
            PresenterAction.HideZoom -> _state.update { it.copy(isZoomVisible = false) }
            PresenterAction.ShowTimer -> _state.update { it.copy(timer = it.timer ?: TimerState()) }
            PresenterAction.HideTimer -> {
                resetTimer()
                _state.update { it.copy(timer = null) }
            }
            PresenterAction.ToggleTimer -> if (counting == null) startTimer() else stopTimer()
            PresenterAction.ResetTimer -> resetTimer()
        }
    }

    private fun startPointing() {
        val sensitivity = _state.value.presentation?.pointerSensitivity ?: return
        pointing?.cancel()
        pointing = viewModelScope.launch { pointWithGyroscope(deviceId, sensitivity) }
    }

    private fun startTimer() {
        // Count from the clock instead of adding up delays, so the time doesn't drift
        val start = timeSource.markNow() - elapsed
        startedAt = start
        counting = viewModelScope.launch {
            while (true) {
                showTimer(isRunning = true, start.elapsedNow())
                delay(TICK)
            }
        }
    }

    private fun stopTimer() {
        counting?.cancel()
        counting = null
        startedAt?.let { elapsed = it.elapsedNow() }
        startedAt = null
        showTimer(isRunning = false, elapsed)
    }

    private fun resetTimer() {
        stopTimer()
        elapsed = Duration.ZERO
        showTimer(isRunning = false, elapsed)
    }

    private fun showTimer(isRunning: Boolean, elapsed: Duration) = _state.update { state ->
        state.copy(timer = state.timer?.copy(isRunning = isRunning, elapsedSeconds = elapsed.inWholeSeconds))
    }

    private companion object {
        val TICK = 200.milliseconds
    }
}
