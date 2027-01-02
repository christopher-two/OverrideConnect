/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy

@Composable
internal fun NotificationPrivacyDialog(
    privacy: NotificationPrivacy,
    onChange: (NotificationPrivacy) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.privacy_options)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.set_privacy_options),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = SpacingTokens.sm),
                )
                PrivacyOption(
                    text = stringResource(R.string.block_contents),
                    isChecked = privacy.hidesContents,
                    onCheckedChange = { onChange(privacy.copy(hidesContents = it)) },
                )
                PrivacyOption(
                    text = stringResource(R.string.block_images),
                    isChecked = privacy.hidesImages,
                    onCheckedChange = { onChange(privacy.copy(hidesImages = it)) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(CommonR.string.ok))
            }
        },
    )
}

@Composable
private fun PrivacyOption(text: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isChecked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        Checkbox(checked = isChecked, onCheckedChange = null)
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
