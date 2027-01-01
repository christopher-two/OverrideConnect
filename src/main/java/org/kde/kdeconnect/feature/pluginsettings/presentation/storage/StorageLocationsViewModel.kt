/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.CheckStorageNameUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DeleteStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DescribeStorageFolderUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObserveStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SaveStorageLocationUseCase

class StorageLocationsViewModel(
    private val deviceId: String,
    observeStorageLocations: ObserveStorageLocationsUseCase,
    private val describeStorageFolder: DescribeStorageFolderUseCase,
    private val checkStorageName: CheckStorageNameUseCase,
    private val saveStorageLocation: SaveStorageLocationUseCase,
    private val deleteStorageLocations: DeleteStorageLocationsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StorageLocationsState())
    val state: StateFlow<StorageLocationsState> = _state.asStateFlow()

    init {
        observeStorageLocations(deviceId)
            .onEach { locations -> _state.update { it.copy(locations = locations) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: StorageLocationsAction) {
        when (action) {
            StorageLocationsAction.Add -> _state.update { it.copy(editor = StorageLocationEditor()) }
            is StorageLocationsAction.Press -> press(action.location)
            is StorageLocationsAction.LongPress -> _state.update {
                if (it.selectedUris == null) it.copy(selectedUris = setOf(action.location.folder.uri)) else it
            }
            StorageLocationsAction.StopSelecting -> _state.update { it.copy(selectedUris = null) }
            StorageLocationsAction.DeleteSelected -> deleteSelected()
            is StorageLocationsAction.PickFolder -> pickFolder(action.uri)
            is StorageLocationsAction.ChangeName -> changeName(action.name)
            StorageLocationsAction.Save -> save()
            StorageLocationsAction.CloseEditor -> _state.update { it.copy(editor = null) }
        }
    }

    private fun press(location: StorageLocation) = _state.update { state ->
        val uri = location.folder.uri
        when (val selected = state.selectedUris) {
            null -> state.copy(editor = StorageLocationEditor(editing = location))
            else -> state.copy(selectedUris = if (uri in selected) selected - uri else selected + uri)
        }
    }

    private fun deleteSelected() {
        val selected = _state.value.selectedUris ?: return
        _state.update { it.copy(selectedUris = null) }
        if (selected.isNotEmpty()) viewModelScope.launch { deleteStorageLocations(deviceId, selected) }
    }

    private fun pickFolder(uri: String) {
        val picked = describeStorageFolder(uri)
        _state.update { state ->
            val editor = state.editor ?: return@update state
            val changed = if (state.locations.any { it.folder.uri == picked.folder.uri }) {
                editor.copy(isFolderTaken = true)
            } else {
                editor.copy(folder = picked.folder, isFolderTaken = false).named(picked.name, state.locations)
            }
            state.copy(editor = changed)
        }
    }

    private fun changeName(name: String) = _state.update { state ->
        state.copy(editor = state.editor?.named(name.withoutForbiddenCharacters(), state.locations))
    }

    private fun save() {
        val editor = _state.value.editor?.takeIf { it.canSave } ?: return
        val folder = editor.folder ?: return
        _state.update { it.copy(editor = null) }
        viewModelScope.launch { saveStorageLocation(deviceId, StorageLocation(editor.name, folder)) }
    }

    private fun StorageLocationEditor.named(name: String, locations: List<StorageLocation>) =
        copy(name = name, nameError = checkStorageName(name, locations, editing))

    /** The computers see the names as folders. */
    private fun String.withoutForbiddenCharacters(): String =
        map { if (it in FORBIDDEN_CHARACTERS) '_' else it }.joinToString("")

    private companion object {
        const val FORBIDDEN_CHARACTERS = "/\\><|:&?*"
    }
}
