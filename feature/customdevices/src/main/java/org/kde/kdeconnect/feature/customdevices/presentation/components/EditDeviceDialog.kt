/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.feature.customdevices.R
import org.kde.kdeconnect.feature.customdevices.presentation.HostFormState
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews

@Composable
fun EditDeviceDialog(
    form: HostFormState,
    onTextChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_device_dialog_title)) },
        text = { HostTextField(form = form, onTextChange = onTextChange) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(CommonR.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CommonR.string.cancel)) }
        },
    )
}

@KdePortraitThemePreviews
@Composable
private fun EditDeviceDialogPreview() {
    KdeTheme {
        EditDeviceDialog(form = HostFormState("192.168.1.1"), onTextChange = {}, onConfirm = {}, onDismiss = {})
    }
}
