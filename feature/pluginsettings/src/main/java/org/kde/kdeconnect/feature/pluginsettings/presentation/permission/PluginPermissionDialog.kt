/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.permission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.protocol.PluginKeys

/** What a plugin has to say about a permission it lacks. */
@Composable
fun PluginPermissionDialog(
    viewModel: PluginPermissionViewModel,
    deviceId: String,
    pluginKey: String,
    isOptional: Boolean,
    onOpenPluginSettings: () -> Unit,
    onFinished: () -> Unit,
) {
    val dialog = remember(deviceId, pluginKey, isOptional) { viewModel.dialogOf(deviceId, pluginKey, isOptional) }
    if (dialog == null) {
        LaunchedEffect(Unit) { onFinished() }
        return
    }
    PluginDialogHost(
        dialog = dialog,
        onOpenPluginSettings = onOpenPluginSettings,
        onShareFolderPicked = { uri -> viewModel.onShareFolderPicked(deviceId, uri) },
        onPermissionsChanged = viewModel::onPermissionsChanged,
        icon = if (pluginKey == PluginKeys.NOTIFICATIONS) AppIcons.NotificationsActive else AppIcons.Lock,
        onFinished = onFinished,
    )
}
