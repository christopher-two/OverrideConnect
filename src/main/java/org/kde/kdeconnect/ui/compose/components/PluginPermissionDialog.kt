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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.plugins.PluginDialogSpec
import org.kde.kdeconnect.plugins.share.ShareDestination
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeShapeBadge
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

/**
 * Renders a [PluginDialogSpec] as a bottom sheet and handles the requested action
 * (requesting permissions, opening a system settings screen, opening plugin settings, ...).
 *
 * The caller must keep this composable in the composition until [onFinished] is called.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginDialogHost(
    dialog: PluginDialogSpec,
    deviceId: String? = null,
    pluginKey: String? = null,
    icon: ImageVector = AppIcons.Lock,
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
    val negativeText = dialog.negativeButtonRes?.let { stringResource(R.string.device_not_now) }

    val onPositiveClick: () -> Unit = {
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
    }

    ModalBottomSheet(
        onDismissRequest = { complete() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KdeShapeBadge(
                size = 96.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(44.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (message.isNotEmpty()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = onPositiveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ButtonDefaults.LargeContainerHeight),
                contentPadding = ButtonDefaults.LargeContentPadding,
            ) {
                Text(positiveText, style = MaterialTheme.typography.titleMedium)
            }
            if (negativeText != null) {
                TextButton(
                    onClick = { complete() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.LargeContainerHeight),
                    contentPadding = ButtonDefaults.LargeContentPadding,
                ) {
                    Text(negativeText, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
