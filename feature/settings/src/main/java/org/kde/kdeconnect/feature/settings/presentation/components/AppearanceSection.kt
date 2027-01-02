/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.KdeToggleGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.ListPreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.settings.R
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ColorSource
import org.kde.kdeconnect.feature.settings.domain.model.ColorSpecVersion
import org.kde.kdeconnect.feature.settings.domain.model.ContrastLevel
import org.kde.kdeconnect.feature.settings.domain.model.PaletteStyle

@Composable
internal fun AppearanceSection(
    appearance: Appearance,
    onAppearanceChange: (Appearance) -> Unit,
) {
    PreferenceCategory(title = stringResource(R.string.theme_appearance_title))
    KdeGroup {
        if (appearance.canUseWallpaper) {
            OptionsCard(title = stringResource(R.string.theme_color_source_title), icon = AppIcons.Palette) {
                KdeToggleGroup(
                    options = ColorSource.entries.map { stringResource(it.labelRes) },
                    selectedIndex = appearance.colorSource.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(colorSource = ColorSource.entries[it])) },
                )
            }
        }
        if (appearance.colorSource == ColorSource.Custom) {
            OptionsCard(title = stringResource(R.string.theme_seed_color_title), icon = AppIcons.Colorize) {
                SeedColorPicker(
                    selectedColor = appearance.seedColor,
                    onSelect = { onAppearanceChange(appearance.copy(seedColor = it)) },
                )
            }
            ListPreferenceRow(
                title = stringResource(R.string.theme_palette_style_title),
                // In the order of PaletteStyle
                entries = stringArrayResource(R.array.theme_palette_style_list).toList(),
                values = PaletteStyle.entries.map { it.name },
                value = appearance.paletteStyle.name,
                icon = AppIcons.Tune,
                onValueChange = { onAppearanceChange(appearance.copy(paletteStyle = PaletteStyle.valueOf(it))) },
            )
            OptionsCard(title = stringResource(R.string.theme_contrast_title), icon = AppIcons.Contrast) {
                KdeToggleGroup(
                    // In the order of ContrastLevel
                    options = stringArrayResource(R.array.theme_contrast_list).toList(),
                    selectedIndex = appearance.contrast.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(contrast = ContrastLevel.entries[it])) },
                )
            }
            OptionsCard(title = stringResource(R.string.theme_spec_title), icon = AppIcons.Layers) {
                KdeToggleGroup(
                    options = ColorSpecVersion.entries.map { stringResource(it.labelRes) },
                    selectedIndex = appearance.colorSpec.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(colorSpec = ColorSpecVersion.entries[it])) },
                )
            }
        }
    }
}

@get:StringRes
private val ColorSource.labelRes: Int
    get() = when (this) {
        ColorSource.Wallpaper -> R.string.theme_color_source_wallpaper
        ColorSource.Custom -> R.string.theme_color_source_custom
    }

@get:StringRes
private val ColorSpecVersion.labelRes: Int
    get() = when (this) {
        ColorSpecVersion.Spec2021 -> R.string.theme_spec_2021
        ColorSpecVersion.Spec2025 -> R.string.theme_spec_2025
    }
