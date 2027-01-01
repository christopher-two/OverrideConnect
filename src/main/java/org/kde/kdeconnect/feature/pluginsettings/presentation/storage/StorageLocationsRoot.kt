/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.components.StorageLocationDialog
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.components.StorageLocationRow
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.components.StorageSelectionBar
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun StorageLocationsRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    viewModel: StorageLocationsViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) viewModel.onAction(StorageLocationsAction.PickFolder(uri.toString()))
    }

    BackHandler(enabled = state.selectedUris != null) {
        viewModel.onAction(StorageLocationsAction.StopSelecting)
    }

    StorageLocationsScreen(
        state = state,
        onAction = viewModel::onAction,
        paddingValues = paddingValues,
    )

    state.editor?.let { editor ->
        StorageLocationDialog(
            editor = editor,
            onPickFolder = { folderPicker.launch(null) },
            onAction = viewModel::onAction,
        )
    }
}

@Composable
internal fun StorageLocationsScreen(
    state: StorageLocationsState,
    onAction: (StorageLocationsAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val selectedUris = state.selectedUris
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        if (selectedUris != null) {
            StorageSelectionBar(
                count = selectedUris.size,
                onCancel = { onAction(StorageLocationsAction.StopSelecting) },
                onDelete = { onAction(StorageLocationsAction.DeleteSelected) },
            )
        }
        val rowCount = state.locations.size + 1
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = SpacingTokens.md, end = SpacingTokens.md, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.segment),
        ) {
            item {
                PreferenceCategory(title = stringResource(R.string.sftp_preference_configured_storage_locations))
            }
            itemsIndexed(items = state.locations, key = { _, location -> location.folder.uri }) { index, location ->
                StorageLocationRow(
                    location = location,
                    isSelected = selectedUris?.let { location.folder.uri in it },
                    onClick = { onAction(StorageLocationsAction.Press(location)) },
                    onLongClick = { onAction(StorageLocationsAction.LongPress(location)) },
                    modifier = Modifier.clip(segmentShape(index, rowCount)),
                )
            }
            item {
                PreferenceRow(
                    title = stringResource(R.string.sftp_preference_add_storage_location_title),
                    enabled = selectedUris == null,
                    onClick = { onAction(StorageLocationsAction.Add) },
                    trailing = { Icon(imageVector = AppIcons.Add, contentDescription = null) },
                    modifier = Modifier.clip(segmentShape(rowCount - 1, rowCount)),
                )
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun StorageLocationsPreview() {
    KdeTheme {
        StorageLocationsScreen(
            state = StorageLocationsState(
                locations = listOf(
                    StorageLocation("Camera", StorageFolder("content://a", "primary:DCIM")),
                    StorageLocation("Music", StorageFolder("content://b", "primary:Music")),
                ),
                selectedUris = setOf("content://a"),
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
