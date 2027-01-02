/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.PermissionRequest
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ApplyGrantedPermissionUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.GetMissingPermissionsUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveDeviceListUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveNetworkStatusUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.RequestPermissionUseCase

class DeviceListViewModel(
    observeLocalDeviceName: ObserveLocalDeviceNameUseCase,
    observeDeviceList: ObserveDeviceListUseCase,
    observeNetworkStatus: ObserveNetworkStatusUseCase,
    private val getMissingPermissions: GetMissingPermissionsUseCase,
    private val requestPermission: RequestPermissionUseCase,
    private val applyGrantedPermission: ApplyGrantedPermissionUseCase,
    private val refreshConnections: RefreshConnectionsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceListState())
    val state: StateFlow<DeviceListState> = _state.asStateFlow()

    private val _events = Channel<DeviceListEvent>(Channel.BUFFERED)
    val events: Flow<DeviceListEvent> = _events.receiveAsFlow()

    private val missingPermissions = MutableStateFlow<Set<AppPermission>?>(null)
    private val networkRechecks = MutableStateFlow(0)

    init {
        // A network can become trusted because a device on it was added, so each change checks it too
        val devices = observeDeviceList().onEach { networkRechecks.update { it + 1 } }
        combine(
            observeLocalDeviceName(),
            devices,
            observeNetworkStatus(networkRechecks),
            missingPermissions.filterNotNull(),
        ) { thisDeviceName, devices, network, missingPermissions ->
            _state.update {
                it.copy(
                    isLoading = false,
                    thisDeviceName = thisDeviceName,
                    warnings = deviceListWarnings(missingPermissions, network, devices),
                    devices = devices,
                )
            }
        }.launchIn(viewModelScope)
        checkPermissions()
    }

    fun onAction(action: DeviceListAction) {
        when (action) {
            DeviceListAction.ScreenStarted -> viewModelScope.launch { refreshConnections() }
            DeviceListAction.ScreenResumed -> {
                checkPermissions()
                networkRechecks.update { it + 1 }
            }
            DeviceListAction.Refresh -> refresh()
            is DeviceListAction.RequestPermission -> viewModelScope.launch {
                _events.send(
                    when (requestPermission(action.permission, action.canExplain)) {
                        PermissionRequest.AskForIt -> DeviceListEvent.RequestPermission(action.permission)
                        PermissionRequest.OpenAppSettings -> DeviceListEvent.OpenAppSettings
                    }
                )
            }
            is DeviceListAction.PermissionGranted -> {
                checkPermissions()
                viewModelScope.launch { applyGrantedPermission(action.permission) }
            }
        }
    }

    private fun checkPermissions() {
        viewModelScope.launch { missingPermissions.value = getMissingPermissions() }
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
