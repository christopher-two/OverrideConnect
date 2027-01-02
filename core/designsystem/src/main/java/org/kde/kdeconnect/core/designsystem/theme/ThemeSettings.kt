/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.theme

import android.content.SharedPreferences
import android.os.Build
import com.materialkolor.Contrast
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec

/** Snapshot of the theme-related preferences. */
internal data class ThemeSettings(
    val mode: String,
    val useWallpaper: Boolean,
    val seedColor: Int,
    val paletteStyle: PaletteStyle,
    val contrast: Contrast,
    val specVersion: ColorSpec.SpecVersion,
)

internal fun readThemeSettings(preferences: SharedPreferences): ThemeSettings {
    val sdkSupportsWallpaper = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val source = preferences.getString(ThemePreferences.KEY_COLOR_SOURCE, ThemePreferences.DEFAULT_COLOR_SOURCE)
        ?: ThemePreferences.DEFAULT_COLOR_SOURCE
    return ThemeSettings(
        mode = preferences.getString(ThemePreferences.KEY_APP_THEME, ThemePreferences.DEFAULT_MODE) ?: ThemePreferences.DEFAULT_MODE,
        useWallpaper = sdkSupportsWallpaper && source == ThemePreferences.SOURCE_WALLPAPER,
        seedColor = preferences.getInt(ThemePreferences.KEY_SEED_COLOR, ThemePreferences.DEFAULT_SEED_COLOR),
        paletteStyle = runCatching {
            PaletteStyle.valueOf(
                preferences.getString(ThemePreferences.KEY_PALETTE_STYLE, ThemePreferences.DEFAULT_PALETTE_STYLE)
                    ?: ThemePreferences.DEFAULT_PALETTE_STYLE
            )
        }.getOrDefault(PaletteStyle.TonalSpot),
        contrast = runCatching {
            Contrast.valueOf(
                preferences.getString(ThemePreferences.KEY_CONTRAST, ThemePreferences.DEFAULT_CONTRAST)
                    ?: ThemePreferences.DEFAULT_CONTRAST
            )
        }.getOrDefault(Contrast.Default),
        specVersion = if (
            preferences.getString(ThemePreferences.KEY_SPEC_VERSION, ThemePreferences.DEFAULT_SPEC_VERSION) == ThemePreferences.SPEC_2021
        ) {
            ColorSpec.SpecVersion.SPEC_2021
        } else {
            ColorSpec.SpecVersion.SPEC_2025
        },
    )
}
