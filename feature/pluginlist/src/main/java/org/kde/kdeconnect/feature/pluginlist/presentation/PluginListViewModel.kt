/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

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
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.GroupPluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.ObserveDevicePluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.SetPluginEnabledUseCase

class PluginListViewModel(
    private val deviceId: String,
    observeDevicePlugins: ObserveDevicePluginsUseCase,
    private val groupPlugins: GroupPluginsUseCase,
    private val setPluginEnabled: SetPluginEnabledUseCase,
    private val getDeviceStats: GetDeviceStatsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PluginListState())
    val state: StateFlow<PluginListState> = _state.asStateFlow()

    private val _events = Channel<PluginListEvent>(Channel.BUFFERED)
    val events: Flow<PluginListEvent> = _events.receiveAsFlow()

    init {
        observeDevicePlugins(deviceId)
            .onEach { device ->
                if (device == null) {
                    _events.send(PluginListEvent.Close)
                } else {
                    _state.update {
                        it.copy(deviceName = device.deviceName, sections = groupPlugins(device.plugins))
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: PluginListAction) {
        when (action) {
            is PluginListAction.SetPluginEnabled -> viewModelScope.launch {
                setPluginEnabled(deviceId, action.pluginKey, action.isEnabled)
            }
            PluginListAction.ShowStats -> viewModelScope.launch {
                val stats = getDeviceStats(deviceId)
                _state.update { it.copy(stats = stats) }
            }
            PluginListAction.HideStats -> _state.update { it.copy(stats = null) }
        }
    }
}
