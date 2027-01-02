/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageNameError
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationEditor
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsAction

@Composable
internal fun StorageLocationDialog(
    editor: StorageLocationEditor,
    onPickFolder: () -> Unit,
    onAction: (StorageLocationsAction) -> Unit,
) {
    val titleRes = if (editor.editing == null) {
        R.string.sftp_preference_add_storage_location_title
    } else {
        R.string.sftp_preference_edit_storage_location
    }
    AlertDialog(
        onDismissRequest = { onAction(StorageLocationsAction.CloseEditor) },
        title = { Text(stringResource(titleRes)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                if (editor.folder == null) {
                    FolderPickerButton(isFolderTaken = editor.isFolderTaken, onClick = onPickFolder)
                } else {
                    KdeTextField(
                        value = editor.folder.path,
                        onValueChange = {},
                        enabled = false,
                        label = stringResource(R.string.sftp_storage_preference_storage_location),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                KdeTextField(
                    value = editor.name,
                    onValueChange = { onAction(StorageLocationsAction.ChangeName(it)) },
                    enabled = editor.folder != null,
                    label = stringResource(R.string.sftp_storage_preference_display_name),
                    errorMessage = editor.nameError?.let { stringResource(it.messageRes) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = editor.canSave, onClick = { onAction(StorageLocationsAction.Save) }) {
                Text(stringResource(CommonR.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(StorageLocationsAction.CloseEditor) }) {
                Text(stringResource(CommonR.string.cancel))
            }
        },
    )
}

@Composable
private fun FolderPickerButton(isFolderTaken: Boolean, onClick: () -> Unit) {
    Text(
        text = stringResource(R.string.sftp_storage_preference_storage_location),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FilledTonalButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.sftp_storage_preference_click_to_select))
    }
    if (isFolderTaken) {
        Text(
            text = stringResource(R.string.sftp_storage_preference_storage_location_already_configured),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@get:StringRes
private val StorageNameError.messageRes: Int
    get() = when (this) {
        StorageNameError.Empty -> R.string.sftp_storage_preference_display_name_cannot_be_empty
        StorageNameError.AlreadyUsed -> R.string.sftp_storage_preference_display_name_already_used
    }
