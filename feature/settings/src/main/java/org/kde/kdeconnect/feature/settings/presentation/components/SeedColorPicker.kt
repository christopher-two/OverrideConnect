/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.designsystem.theme.ThemePreferences
import org.kde.kdeconnect.feature.settings.R

@Composable
internal fun SeedColorPicker(
    selectedColor: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemePreferences.SEED_COLORS.zip(SEED_COLOR_NAMES).forEach { (color, nameRes) ->
            ColorSwatch(
                color = Color(color),
                name = stringResource(nameRes),
                isSelected = color == selectedColor,
                onSelect = { onSelect(color) },
            )
        }
    }
}

/** The names of [ThemePreferences.SEED_COLORS], in the same order. */
private val SEED_COLOR_NAMES = listOf(
    R.string.theme_seed_kde_blue,
    R.string.theme_seed_purple,
    R.string.theme_seed_blue,
    R.string.theme_seed_teal,
    R.string.theme_seed_green,
    R.string.theme_seed_orange,
    R.string.theme_seed_red,
    R.string.theme_seed_pink,
    R.string.theme_seed_indigo,
    R.string.theme_seed_brown,
)

@Composable
private fun ColorSwatch(
    color: Color,
    name: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .selectable(selected = isSelected, onClick = onSelect, role = Role.RadioButton)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(ShapeTokens.pill)
                .background(color),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    tint = mostContrasting(
                        background = color,
                        candidates = listOf(
                            MaterialTheme.colorScheme.scrim,
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.onSurface,
                        ),
                    ),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

/** The swatch is any color, so none of the theme is made to go on it. */
private fun mostContrasting(background: Color, candidates: List<Color>): Color =
    candidates.maxBy { abs(it.luminance() - background.luminance()) }

@KdePortraitThemePreviews
@Composable
private fun SeedColorPickerPreview() {
    KdeTheme { SeedColorPicker(selectedColor = ThemePreferences.DEFAULT_SEED_COLOR, onSelect = {}) }
}
