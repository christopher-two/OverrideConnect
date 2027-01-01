/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.components.KdeToggleGroup
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

/** A row of a group of settings where all the options are in sight. */
@Composable
internal fun OptionsCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    options: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceBright, ShapeTokens.compact)
            .padding(SpacingTokens.md),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            icon?.let { KdeRowIcon(icon = it) }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        options()
    }
}

@KdePortraitThemePreviews
@Composable
private fun OptionsCardPreview() {
    KdeTheme {
        OptionsCard(title = "Contrast", icon = AppIcons.Contrast) {
            KdeToggleGroup(options = listOf("Default", "Medium"), selectedIndex = 0, onSelect = {})
        }
    }
}
