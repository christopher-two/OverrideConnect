/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.settings.R

@Composable
internal fun BluetoothPermissionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(UiR.string.location_permission_needed_title)) },
        text = { Text(stringResource(R.string.bluetooth_permission_needed_desc)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(CommonR.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(CommonR.string.cancel))
            }
        },
    )
}
