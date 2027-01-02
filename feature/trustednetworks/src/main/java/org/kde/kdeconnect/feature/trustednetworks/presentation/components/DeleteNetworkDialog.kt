/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.feature.trustednetworks.R

@Composable
fun DeleteNetworkDialog(
    network: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(stringResource(R.string.trusted_network_delete_message, network)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.trusted_network_delete_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CommonR.string.cancel)) }
        },
    )
}

@KdePortraitThemePreviews
@Composable
private fun DeleteNetworkDialogPreview() {
    KdeTheme {
        DeleteNetworkDialog(network = "Home", onConfirm = {}, onDismiss = {})
    }
}
