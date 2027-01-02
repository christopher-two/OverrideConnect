/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.widget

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
import org.kde.kdeconnect.feature.runcommand.domain.usecase.AssignWidgetDeviceUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveWidgetDevicesUseCase

class WidgetDeviceViewModel(
    private val widgetId: Int,
    observeWidgetDevices: ObserveWidgetDevicesUseCase,
    private val assignWidgetDevice: AssignWidgetDeviceUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WidgetDeviceState())
    val state: StateFlow<WidgetDeviceState> = _state.asStateFlow()

    private val _events = Channel<WidgetDeviceEvent>(Channel.BUFFERED)
    val events: Flow<WidgetDeviceEvent> = _events.receiveAsFlow()

    init {
        observeWidgetDevices()
            .onEach { devices -> _state.update { it.copy(devices = devices) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: WidgetDeviceAction) {
        when (action) {
            is WidgetDeviceAction.ChooseDevice -> viewModelScope.launch {
                assignWidgetDevice(widgetId, action.deviceId)
                _events.send(WidgetDeviceEvent.DeviceAssigned)
            }
        }
    }
}
