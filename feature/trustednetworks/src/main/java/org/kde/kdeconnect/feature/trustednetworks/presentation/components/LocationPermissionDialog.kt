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
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.trustednetworks.R

/** Explains why the location permission is needed before the system asks for it. */
@Composable
fun LocationPermissionDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(UiR.string.location_permission_needed_title)) },
        text = { Text(stringResource(R.string.location_permission_needed_desc)) },
        confirmButton = {
            TextButton(onClick = onAccept) { Text(stringResource(CommonR.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CommonR.string.cancel)) }
        },
    )
}

@KdePortraitThemePreviews
@Composable
private fun LocationPermissionDialogPreview() {
    KdeTheme {
        LocationPermissionDialog(onAccept = {}, onDismiss = {})
    }
}
