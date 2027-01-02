/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.remoteinput.R

@Composable
fun MicrophonePermissionDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(UiR.string.pref_plugin_mousepad)) },
        text = { Text(stringResource(R.string.bigscreen_optional_permission_explanation)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(CommonR.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CommonR.string.cancel)) }
        },
    )
}

@KdeThemePreviews
@Composable
private fun MicrophonePermissionDialogPreview() {
    KdeTheme {
        MicrophonePermissionDialog(onConfirm = {}, onDismiss = {})
    }
}
