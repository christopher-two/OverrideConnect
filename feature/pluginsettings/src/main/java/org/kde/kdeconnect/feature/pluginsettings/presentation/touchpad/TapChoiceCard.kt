/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.touchpad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import org.kde.kdeconnect.core.designsystem.components.preferences.ChoiceDialog
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

/** What a tap does. Pressing it lets the user choose something else. */
@Composable
internal fun TapChoiceCard(
    fingers: String,
    entries: List<String>,
    values: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isChoosing by remember { mutableStateOf(false) }
    val selectedIndex = values.indexOf(value)

    Column(
        modifier = modifier
            .clip(ShapeTokens.prominent)
            .background(MaterialTheme.colorScheme.surfaceBright)
            .clickable { isChoosing = true }
            .padding(horizontal = SpacingTokens.sm, vertical = SpacingTokens.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = entries.getOrNull(selectedIndex) ?: value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = fingers,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }

    if (isChoosing) {
        ChoiceDialog(
            title = fingers,
            entries = entries,
            selectedIndex = selectedIndex,
            onSelect = { index -> values.getOrNull(index)?.let(onValueChange) },
            onDismiss = { isChoosing = false },
        )
    }
}
