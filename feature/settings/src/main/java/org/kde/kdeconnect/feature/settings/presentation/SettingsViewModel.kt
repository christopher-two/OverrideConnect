/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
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
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.CleanDeviceNameUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ExportLogsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveConnectionSettingsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveServiceNotificationUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.RenameLocalDeviceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetBluetoothEnabledUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetServiceNotificationVisibleUseCase

class SettingsViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeLocalDeviceName: ObserveLocalDeviceNameUseCase,
    observeAppearance: ObserveAppearanceUseCase,
    observeConnectionSettings: ObserveConnectionSettingsUseCase,
    observeServiceNotification: ObserveServiceNotificationUseCase,
    private val cleanDeviceName: CleanDeviceNameUseCase,
    private val renameLocalDevice: RenameLocalDeviceUseCase,
    private val setAppearance: SetAppearanceUseCase,
    private val setBluetoothEnabled: SetBluetoothEnabledUseCase,
    private val setServiceNotificationVisible: SetServiceNotificationVisibleUseCase,
    private val exportLogs: ExportLogsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(renameForm = savedStateHandle.get<String>(KEY_TYPED_NAME)?.let { RenameFormState(it) })
    )
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    init {
        observeLocalDeviceName()
            .onEach { name -> _state.update { it.copy(deviceName = name) } }
            .launchIn(viewModelScope)
        observeAppearance()
            .onEach { appearance -> _state.update { it.copy(appearance = appearance) } }
            .launchIn(viewModelScope)
        observeConnectionSettings()
            .onEach { connection -> _state.update { it.copy(connection = connection) } }
            .launchIn(viewModelScope)
        observeServiceNotification()
            .onEach { notification -> _state.update { it.copy(notification = notification) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.StartRenaming -> setRenameForm(RenameFormState(_state.value.deviceName))
            is SettingsAction.NameChange -> setRenameForm(RenameFormState(cleanDeviceName(action.name)))
            SettingsAction.ConfirmRenaming -> confirmRenaming()
            SettingsAction.CancelRenaming -> setRenameForm(null)
            is SettingsAction.ChangeAppearance -> viewModelScope.launch { setAppearance(action.appearance) }
            is SettingsAction.SetNotificationVisible ->
                viewModelScope.launch { setServiceNotificationVisible(action.isVisible) }
            is SettingsAction.SetBluetoothEnabled -> viewModelScope.launch {
                val isAllowed = setBluetoothEnabled(action.isEnabled)
                _state.update { it.copy(isBluetoothPermissionExplained = !isAllowed) }
            }
            SettingsAction.AcceptBluetoothExplanation -> {
                _state.update { it.copy(isBluetoothPermissionExplained = false) }
                viewModelScope.launch { _events.send(SettingsEvent.RequestBluetoothPermissions) }
            }
            SettingsAction.DismissBluetoothExplanation ->
                _state.update { it.copy(isBluetoothPermissionExplained = false) }
            is SettingsAction.ExportLogs -> viewModelScope.launch { exportLogs(action.destination) }
        }
    }

    private fun confirmRenaming() {
        val form = _state.value.renameForm ?: return
        viewModelScope.launch {
            setRenameForm(if (renameLocalDevice(form.name)) null else form.copy(isInvalid = true))
        }
    }

    private fun setRenameForm(form: RenameFormState?) {
        savedStateHandle[KEY_TYPED_NAME] = form?.name
        _state.update { it.copy(renameForm = form) }
    }

    private companion object {
        const val KEY_TYPED_NAME = "typed_name"
    }
}
