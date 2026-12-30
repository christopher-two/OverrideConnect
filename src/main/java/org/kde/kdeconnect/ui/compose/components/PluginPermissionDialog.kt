/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.plugins.PluginDialogSpec
import org.kde.kdeconnect.plugins.share.ShareDestination
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect_tp.R

/**
 * Renders a [PluginDialogSpec] as a Compose dialog and handles the requested action
 * (requesting permissions, opening a system settings screen, opening plugin settings, ...).
 *
 * The caller must keep this composable in the composition until [onFinished] is called.
 */
@Composable
fun PluginDialogHost(
    dialog: PluginDialogSpec,
    deviceId: String? = null,
    pluginKey: String? = null,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    var visible by remember(dialog) { mutableStateOf(true) }
    var finished by remember(dialog) { mutableStateOf(false) }

    val complete: () -> Unit = {
        if (!finished) {
            finished = true
            visible = false
            dialog.onDismiss?.invoke()
            onFinished()
        }
    }

    val openDocumentTreeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            ShareDestination.saveStorageLocationPreference(context, uri)
        }
        complete()
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (dialog.reloadPluginsOnResult && results.containsValue(true)) {
            KdeConnect.getInstance().reloadAllDevicePlugins()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            results[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true
        ) {
            openDocumentTreeLauncher.launch(null)
        } else {
            complete()
        }
    }

    val startActivityForResultLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        KdeConnect.getInstance().reloadAllDevicePlugins()
        complete()
    }

    if (!visible) return

    val title = dialog.title ?: dialog.titleRes?.let { stringResource(it) } ?: ""
    val message = dialog.message ?: dialog.messageRes?.let { stringResource(it) } ?: ""
    val positiveText = dialog.positiveButtonRes?.let { stringResource(it) }
        ?: stringResource(R.string.ok)
    val negativeText = dialog.negativeButtonRes?.let { stringResource(it) }

    AlertDialog(
        onDismissRequest = {
            complete()
        },
        title = { Text(title) },
        text = { if (message.isNotEmpty()) Text(message) },
        confirmButton = {
            TextButton(onClick = {
                when {
                    dialog.permissions.isNotEmpty() -> {
                        visible = false
                        permissionsLauncher.launch(dialog.permissions)
                    }

                    !dialog.intentAction.isNullOrEmpty() -> {
                        val action = dialog.intentAction!!
                        val intent = if (!dialog.intentUri.isNullOrEmpty()) {
                            Intent(action, dialog.intentUri!!.toUri())
                        } else {
                            Intent(action)
                        }
                        try {
                            if (dialog.reloadPluginsOnResult) {
                                visible = false
                                startActivityForResultLauncher.launch(intent)
                            } else {
                                context.startActivity(intent)
                                complete()
                            }
                        } catch (_: ActivityNotFoundException) {
                            complete()
                        }
                    }

                    dialog.openPluginSettings && deviceId != null -> {
                        visible = false
                        context.startActivity(
                            PluginSettingsActivity.createIntent(context, deviceId, pluginKey)
                        )
                        complete()
                    }

                    else -> {
                        dialog.onPositive?.invoke()
                        complete()
                    }
                }
            }) {
                Text(positiveText)
            }
        },
        dismissButton = negativeText?.let { text ->
            {
                TextButton(onClick = {
                    complete()
                }) {
                    Text(text)
                }
            }
        },
    )
}
