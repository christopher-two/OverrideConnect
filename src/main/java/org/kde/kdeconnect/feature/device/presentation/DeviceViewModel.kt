/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.seconds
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
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.PairingAnswer
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.core.device.usecase.AnswerPairingUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.GetEncryptionInfoUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.HidePairingNotificationUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObserveDeviceUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObservePairingEventsUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.RequestPairingUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.TogglePlaybackUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.UnpairDeviceUseCase

class DeviceViewModel(
    private val deviceId: String,
    observeDevice: ObserveDeviceUseCase,
    observePairingEvents: ObservePairingEventsUseCase,
    private val answerPairing: AnswerPairingUseCase,
    private val requestPairing: RequestPairingUseCase,
    private val unpairDevice: UnpairDeviceUseCase,
    private val hidePairingNotification: HidePairingNotificationUseCase,
    private val getEncryptionInfo: GetEncryptionInfoUseCase,
    private val togglePlayback: TogglePlaybackUseCase,
    private val refreshConnections: RefreshConnectionsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceState())
    val state: StateFlow<DeviceState> = _state.asStateFlow()

    private val _events = Channel<DeviceEvent>(Channel.BUFFERED)
    val events: Flow<DeviceEvent> = _events.receiveAsFlow()

    private var isScreenStarted = false

    init {
        observeDevice(deviceId)
            .onEach { device ->
                if (device == null) _events.send(DeviceEvent.Close)
                _state.update { it.copy(device = device) }
            }
            .launchIn(viewModelScope)
        observePairingEvents(deviceId).onEach(::onPairingEvent).launchIn(viewModelScope)
    }

    fun onAction(action: DeviceAction) {
        when (action) {
            DeviceAction.ScreenStarted -> {
                isScreenStarted = true
                viewModelScope.launch { hidePairingNotification(deviceId) }
            }
            DeviceAction.ScreenStopped -> isScreenStarted = false
            DeviceAction.Refresh -> refresh()
            DeviceAction.RequestPairing -> {
                _state.update { it.copy(pairingError = null) }
                viewModelScope.launch { requestPairing(deviceId) }
            }
            DeviceAction.AcceptPairing -> viewModelScope.launch { answerPairing(deviceId, PairingAnswer.Accept) }
            DeviceAction.RejectPairing -> viewModelScope.launch {
                answerPairing(deviceId, PairingAnswer.Reject)
                _events.send(DeviceEvent.Close)
            }
            DeviceAction.CancelPairing -> viewModelScope.launch { answerPairing(deviceId, PairingAnswer.Reject) }
            DeviceAction.Unpair -> viewModelScope.launch {
                unpairDevice(deviceId)
                _events.send(DeviceEvent.Close)
            }
            DeviceAction.ShowEncryption -> viewModelScope.launch {
                val encryptionInfo = getEncryptionInfo(deviceId)
                _state.update { it.copy(encryptionInfo = encryptionInfo) }
            }
            DeviceAction.HideEncryption -> _state.update { it.copy(encryptionInfo = null) }
            DeviceAction.TogglePlayback -> {
                val playerName = _state.value.device?.nowPlaying?.playerName ?: return
                viewModelScope.launch { togglePlayback(deviceId, playerName) }
            }
        }
    }

    private suspend fun onPairingEvent(event: PairingEvent) {
        when (event) {
            PairingEvent.RequestedByPeer -> {
                _state.update { it.copy(pairingError = null) }
                // The screen already asks the same
                if (isScreenStarted) hidePairingNotification(deviceId)
            }
            PairingEvent.Paired -> if (isScreenStarted) _events.send(DeviceEvent.PairingSucceeded)
            is PairingEvent.Failed -> _state.update { it.copy(pairingError = event.message) }
            PairingEvent.Unpaired -> _state.update { it.copy(pairingError = null) }
        }
    }

    private fun refresh() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            refreshConnections()
            // Devices answer on their own, so there is no end to wait for
            delay(REFRESH_DURATION)
            _state.update { it.copy(isRefreshing = false) }
        }
    }

    private companion object {
        val REFRESH_DURATION = 1.5.seconds
    }
}
