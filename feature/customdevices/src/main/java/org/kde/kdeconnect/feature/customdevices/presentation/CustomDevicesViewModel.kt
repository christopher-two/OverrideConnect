/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.usecase.GetCustomHostsUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.PingHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.RemoveCustomHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.SaveCustomHostUseCase

class CustomDevicesViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getCustomHosts: GetCustomHostsUseCase,
    private val saveCustomHost: SaveCustomHostUseCase,
    private val removeCustomHost: RemoveCustomHostUseCase,
    private val pingHost: PingHostUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        CustomDevicesState(addForm = restoreAddForm(), editForm = restoreEditForm())
    )
    val state: StateFlow<CustomDevicesState> = _state.asStateFlow()

    private val _events = Channel<CustomDevicesEvent>(Channel.BUFFERED)
    val events: Flow<CustomDevicesEvent> = _events.receiveAsFlow()

    /** Changes are applied one at a time and in order, as each one reads the list and writes it back. */
    private val changes = Mutex()

    init {
        change { }
    }

    fun onAction(action: CustomDevicesAction) {
        when (action) {
            is CustomDevicesAction.NewHostChange -> showAddForm(HostFormState(action.text))
            CustomDevicesAction.AddDevice -> change { addDevice() }
            is CustomDevicesAction.StartEditing ->
                showEditForm(HostFormState(text = action.host.value, editedHost = action.host))
            is CustomDevicesAction.EditedHostChange ->
                showEditForm(_state.value.editForm?.copy(text = action.text, error = null))
            CustomDevicesAction.ConfirmEditing -> change { confirmEditing() }
            CustomDevicesAction.DismissEditing -> showEditForm(null)
            is CustomDevicesAction.DeleteDevice -> change { deleteDevice(action.host) }
            is CustomDevicesAction.UndoDeletion -> change { saveCustomHost(action.host.value) }
        }
    }

    private suspend fun addDevice() {
        val form = _state.value.addForm
        val error = saveCustomHost(form.text)
        showAddForm(if (error == null) HostFormState() else form.copy(error = error))
    }

    private suspend fun confirmEditing() {
        val form = _state.value.editForm ?: return
        val error = saveCustomHost(form.text, replacing = form.editedHost)
        showEditForm(if (error == null) null else form.copy(error = error))
    }

    private suspend fun deleteDevice(host: DeviceHost) {
        if (removeCustomHost(host)) _events.send(CustomDevicesEvent.DeviceDeleted(host))
    }

    /** Applies a change and then shows what ended up being stored. */
    private fun change(block: suspend () -> Unit) {
        viewModelScope.launch {
            changes.withLock {
                block()
                showHosts(getCustomHosts())
            }
        }
    }

    private fun showHosts(hosts: List<DeviceHost>) {
        val shownDevices = _state.value.devices.associateBy { it.host }
        val devices = hosts.map { shownDevices[it] ?: CustomDeviceUiModel(it) }
        _state.update { it.copy(isLoading = false, devices = devices) }
        devices.filter { it.host !in shownDevices }.forEach(::ping)
    }

    private fun ping(device: CustomDeviceUiModel) {
        viewModelScope.launch {
            val pingState = pingHost(device.host)?.let(PingState::Success) ?: PingState.Failed
            _state.update { state ->
                state.copy(
                    devices = state.devices.map { if (it.id == device.id) it.copy(pingState = pingState) else it }
                )
            }
        }
    }

    private fun showAddForm(form: HostFormState) {
        savedStateHandle[KEY_NEW_HOST] = form.text
        _state.update { it.copy(addForm = form) }
    }

    private fun showEditForm(form: HostFormState?) {
        savedStateHandle[KEY_EDITED_HOST] = form?.editedHost?.value
        savedStateHandle[KEY_EDITED_TEXT] = form?.text
        _state.update { it.copy(editForm = form) }
    }

    private fun restoreAddForm() = HostFormState(text = savedStateHandle[KEY_NEW_HOST] ?: "")

    private fun restoreEditForm(): HostFormState? {
        val host = savedStateHandle.get<String>(KEY_EDITED_HOST)?.let(DeviceHost::parse) ?: return null
        return HostFormState(text = savedStateHandle[KEY_EDITED_TEXT] ?: host.value, editedHost = host)
    }

    private companion object {
        const val KEY_NEW_HOST = "new_host"
        const val KEY_EDITED_HOST = "edited_host"
        const val KEY_EDITED_TEXT = "edited_text"
    }
}
