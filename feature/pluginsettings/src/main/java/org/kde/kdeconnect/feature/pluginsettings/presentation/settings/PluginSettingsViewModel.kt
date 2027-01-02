/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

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
import org.kde.kdeconnect.core.device.usecase.GetDeviceStatsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ChangePluginSettingUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObservePluginSettingsUseCase

class PluginSettingsViewModel(
    private val deviceId: String,
    pluginKey: String,
    observePluginSettings: ObservePluginSettingsUseCase,
    private val changePluginSetting: ChangePluginSettingUseCase,
    private val getDeviceStats: GetDeviceStatsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PluginSettingsState())
    val state: StateFlow<PluginSettingsState> = _state.asStateFlow()

    private val _events = Channel<PluginSettingsEvent>(Channel.BUFFERED)
    val events: Flow<PluginSettingsEvent> = _events.receiveAsFlow()

    init {
        observePluginSettings(deviceId, pluginKey)
            .onEach { settings ->
                if (settings == null) {
                    _events.send(PluginSettingsEvent.Close)
                } else {
                    _state.update { it.copy(settings = settings) }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: PluginSettingsAction) {
        when (action) {
            is PluginSettingsAction.Change -> viewModelScope.launch { changePluginSetting(deviceId, action.change) }
            PluginSettingsAction.ShowStats -> viewModelScope.launch {
                val stats = getDeviceStats(deviceId)
                _state.update { it.copy(stats = stats) }
            }
            PluginSettingsAction.HideStats -> _state.update { it.copy(stats = null) }
        }
    }
}
