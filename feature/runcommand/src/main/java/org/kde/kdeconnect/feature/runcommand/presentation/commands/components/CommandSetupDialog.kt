/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.runcommand.R

@Composable
fun CommandSetupDialog(onDismiss: () -> Unit) {
    AlertDialog(
        title = {
            Text(
                text = stringResource(R.string.add_command),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = { Text(stringResource(R.string.add_command_description)) },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CommonR.string.ok)) }
        },
    )
}

@KdeThemePreviews
@Composable
private fun CommandSetupDialogPreview() {
    KdeTheme {
        CommandSetupDialog(onDismiss = {})
    }
}
