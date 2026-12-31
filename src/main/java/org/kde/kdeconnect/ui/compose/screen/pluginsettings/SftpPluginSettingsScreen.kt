/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import org.kde.kdeconnect.helpers.StorageHelper
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.sftp.SftpPlugin
import org.kde.kdeconnect.plugins.sftp.SftpStorageHelper
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

private sealed interface StorageDialogMode {
    data object Add : StorageDialogMode
    data class Edit(val original: SftpPlugin.StorageInfo) : StorageDialogMode
}

private fun filterStorageDisplayName(input: String): String {
    val notAllowed = "/\\><|:&?*"
    return buildString {
        for (c in input) {
            append(if (notAllowed.indexOf(c) < 0) c else '_')
        }
    }
}

private fun sortStorageList(list: List<SftpPlugin.StorageInfo>): List<SftpPlugin.StorageInfo> =
    list.sortedWith { si1, si2 ->
        si1.displayName.compareTo(si2.displayName, ignoreCase = true)
    }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SftpPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val storageInfoListKey = stringResource(SftpPlugin.PREFERENCE_KEY_STORAGE_INFO_LIST)

    var storageList by remember(plugin) {
        mutableStateOf(sortStorageList(SftpStorageHelper.getStorageInfoList(context, plugin)))
    }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedUris by remember { mutableStateOf<Set<String>>(emptySet()) }

    var dialogMode by remember { mutableStateOf<StorageDialogMode?>(null) }
    var dialogUri by remember { mutableStateOf<Uri?>(null) }
    var dialogLocationError by remember { mutableStateOf<String?>(null) }
    var dialogDisplayName by remember { mutableStateOf("") }
    var dialogNameError by remember { mutableStateOf<String?>(null) }

    fun exitSelectionMode() {
        selectionMode = false
        selectedUris = emptySet()
    }

    fun saveStorageList(newList: List<SftpPlugin.StorageInfo>) {
        val sorted = sortStorageList(newList)
        storageList = sorted
        prefs.edit {
            putString(
                storageInfoListKey,
                SftpPlugin.StorageInfo.serializeList(sorted),
            )
        }
        plugin.device.launchBackgroundReloadPluginsFromSettings()
    }

    fun openAddDialog() {
        dialogMode = StorageDialogMode.Add
        dialogUri = null
        dialogLocationError = null
        dialogDisplayName = ""
        dialogNameError = null
    }

    fun openEditDialog(info: SftpPlugin.StorageInfo) {
        dialogMode = StorageDialogMode.Edit(info)
        dialogUri = info.uri
        dialogLocationError = null
        dialogDisplayName = info.displayName
        dialogNameError = null
    }

    fun validateDisplayName(name: String, mode: StorageDialogMode): String? {
        if (name.isEmpty()) {
            return context.getString(R.string.sftp_storage_preference_display_name_cannot_be_empty)
        }
        val isOriginalNameUnchanged = mode is StorageDialogMode.Edit && mode.original.displayName == name
        if (!isOriginalNameUnchanged && storageList.any { it.displayName == name }) {
            return context.getString(R.string.sftp_storage_preference_display_name_already_used)
        }
        return null
    }

    val openDocumentTreeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val mode = dialogMode
            if (mode is StorageDialogMode.Add) {
                if (storageList.any { it.uri == uri }) {
                    dialogLocationError = context.getString(
                        R.string.sftp_storage_preference_storage_location_already_configured
                    )
                } else {
                    dialogLocationError = null
                    dialogUri = uri
                    val displayName = runCatching { StorageHelper.getDisplayName(uri) }.getOrElse { "" }
                    dialogDisplayName = displayName
                    dialogNameError = validateDisplayName(displayName, mode)
                }
            }
        }
    }

    BackHandler(enabled = selectionMode) {
        exitSelectionMode()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (selectionMode) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { exitSelectionMode() }) {
                        Text(stringResource(R.string.cancel))
                    }
                    Text(
                        text = selectedUris.size.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                    )
                    IconButton(
                        onClick = {
                            val toDelete = storageList.filter { selectedUris.contains(it.uri.toString()) }
                            for (info in toDelete) {
                                try {
                                    context.contentResolver.releasePersistableUriPermission(
                                        info.uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                                    )
                                } catch (e: SecurityException) {
                                    Log.e("SFTP Settings", "Exception", e)
                                }
                            }
                            saveStorageList(storageList.filterNot { selectedUris.contains(it.uri.toString()) })
                            exitSelectionMode()
                        },
                    ) {
                        Icon(
                            imageVector = AppIcons.Delete,
                            contentDescription = stringResource(R.string.sftp_action_mode_menu_delete),
                        )
                    }
                }
            }
        }

        val totalRows = storageList.size + 1
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                PreferenceCategory(
                    title = stringResource(R.string.sftp_preference_configured_storage_locations)
                )
            }
            itemsIndexed(
                items = storageList,
                key = { _, info -> info.uri.toString() },
            ) { index, info ->
                val key = info.uri.toString()
                val selected = selectedUris.contains(key)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(segmentShape(index, totalRows))
                        .background(MaterialTheme.colorScheme.surfaceBright)
                        .combinedClickable(
                            onClick = {
                                if (selectionMode) {
                                    selectedUris = if (selected) selectedUris - key else selectedUris + key
                                } else {
                                    openEditDialog(info)
                                }
                            },
                            onLongClick = {
                                if (!selectionMode) {
                                    selectionMode = true
                                    selectedUris = setOf(key)
                                }
                            },
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectionMode) {
                        Checkbox(
                            checked = selected,
                            onCheckedChange = { checked ->
                                selectedUris = if (checked) selectedUris + key else selectedUris - key
                            },
                        )
                        Spacer(modifier = Modifier.padding(start = 8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = info.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        val documentId = runCatching { DocumentsContract.getTreeDocumentId(info.uri) }
                            .getOrNull() ?: info.uri.toString()
                        Text(
                            text = documentId,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                PreferenceRow(
                    title = stringResource(R.string.sftp_preference_add_storage_location_title),
                    enabled = !selectionMode,
                    onClick = { openAddDialog() },
                    trailing = {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier.clip(segmentShape(storageList.size, totalRows)),
                )
            }
        }
    }

    val mode = dialogMode
    if (mode != null) {
        val isAdd = mode is StorageDialogMode.Add
        val canConfirm = dialogUri != null &&
            dialogDisplayName.isNotEmpty() &&
            dialogNameError == null
        AlertDialog(
            onDismissRequest = { dialogMode = null },
            title = {
                Text(
                    stringResource(
                        if (isAdd) {
                            R.string.sftp_preference_add_storage_location_title
                        } else {
                            R.string.sftp_preference_edit_storage_location
                        }
                    )
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isAdd && dialogUri == null) {
                        Text(
                            text = stringResource(R.string.sftp_storage_preference_storage_location),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { openDocumentTreeLauncher.launch(null) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.sftp_storage_preference_click_to_select))
                        }
                    } else {
                        TextField(
                            value = dialogUri?.let {
                                runCatching { DocumentsContract.getTreeDocumentId(it) }
                                    .getOrNull() ?: it.toString()
                            } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text(stringResource(R.string.sftp_storage_preference_storage_location)) },
                            isError = dialogLocationError != null,
                            supportingText = dialogLocationError?.let { error ->
                                { Text(error) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (dialogLocationError != null && (isAdd && dialogUri == null)) {
                        Text(
                            text = dialogLocationError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = dialogDisplayName,
                        onValueChange = { input ->
                            val filtered = filterStorageDisplayName(input)
                            dialogDisplayName = filtered
                            dialogNameError = validateDisplayName(filtered, mode)
                        },
                        enabled = dialogUri != null,
                        label = { Text(stringResource(R.string.sftp_storage_preference_display_name)) },
                        isError = dialogNameError != null,
                        supportingText = dialogNameError?.let { error ->
                            { Text(error) }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canConfirm,
                    onClick = {
                        val uri = dialogUri ?: return@TextButton
                        val name = dialogDisplayName
                        when (mode) {
                            StorageDialogMode.Add -> {
                                try {
                                    context.contentResolver.takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                                    )
                                } catch (e: SecurityException) {
                                    Log.e("SFTP Settings", "Exception", e)
                                }
                                saveStorageList(storageList + SftpPlugin.StorageInfo(name, uri))
                            }

                            is StorageDialogMode.Edit -> {
                                val updated = SftpPlugin.StorageInfo(name, uri)
                                saveStorageList(storageList.map { info ->
                                    if (info.uri == mode.original.uri) updated else info
                                })
                            }
                        }
                        dialogMode = null
                    },
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogMode = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}
