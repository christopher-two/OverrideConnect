/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.settings.R

@Composable
internal fun HelpSection(onExportLogs: () -> Unit) {
    PreferenceCategory(title = stringResource(R.string.settings_help_section))
    KdeGroup {
        PreferenceRow(
            title = stringResource(R.string.settings_export_logs),
            summary = stringResource(R.string.settings_export_logs_text),
            icon = AppIcons.Description,
            onClick = onExportLogs,
        )
    }
    Text(
        text = stringResource(R.string.settings_per_device_footer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = SpacingTokens.lg, vertical = SpacingTokens.sm),
    )
}
