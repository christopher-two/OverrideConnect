/*
 * SPDX-FileCopyrightText: 2018 Philip Cohn-Cort <cliabhach@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

import android.os.Build
import com.materialkolor.Contrast
import com.materialkolor.PaletteStyle

/**
 * Theme preference keys and values. The actual Compose theme is applied by
 * [org.kde.kdeconnect.ui.compose.KdeTheme], which observes the stored preferences.
 */
object ThemeUtil {
    // Light / dark / black mode
    const val KEY_APP_THEME: String = "theme_pref"
    @Suppress("MemberVisibilityCanBePrivate")
    const val LIGHT_MODE: String = "light"
    @Suppress("MemberVisibilityCanBePrivate")
    const val DARK_MODE: String = "dark"
    const val DEFAULT_MODE: String = "default"
    const val BLACK_MODE: String = "black"

    // Color source: wallpaper (Android 12+ dynamic color) or a custom seed color
    const val KEY_COLOR_SOURCE: String = "theme_color_source"
    const val SOURCE_WALLPAPER: String = "wallpaper"
    const val SOURCE_CUSTOM: String = "custom"
    val DEFAULT_COLOR_SOURCE: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) SOURCE_WALLPAPER else SOURCE_CUSTOM

    // Seed color (stored as an Int ARGB value)
    const val KEY_SEED_COLOR: String = "theme_seed_color"

    // Palette style, stored as a PaletteStyle enum name
    const val KEY_PALETTE_STYLE: String = "theme_palette_style"
    val DEFAULT_PALETTE_STYLE: String = PaletteStyle.TonalSpot.name

    // Contrast, stored as a Contrast enum name
    const val KEY_CONTRAST: String = "theme_contrast"
    val DEFAULT_CONTRAST: String = Contrast.Default.name

    // Color spec version, stored as "2021" or "2025"
    const val KEY_SPEC_VERSION: String = "theme_spec_version"
    const val SPEC_2021: String = "2021"
    const val SPEC_2025: String = "2025"
    const val DEFAULT_SPEC_VERSION: String = SPEC_2021

    /** Preferences that change the Compose color scheme. */
    val THEME_KEYS: Set<String> = setOf(
        KEY_APP_THEME,
        KEY_COLOR_SOURCE,
        KEY_SEED_COLOR,
        KEY_PALETTE_STYLE,
        KEY_CONTRAST,
        KEY_SPEC_VERSION,
    )

    /**
     * Seed color swatches offered in settings. These are input data for MaterialKolor,
     * not UI colors.
     */
    val SEED_COLORS: List<Int> = listOf(
        0xFF3DAEE9.toInt(), // KDE blue (default)
        0xFF6750A4.toInt(), // purple
        0xFF1E88E5.toInt(), // blue
        0xFF00897B.toInt(), // teal
        0xFF43A047.toInt(), // green
        0xFFFB8C00.toInt(), // orange
        0xFFE53935.toInt(), // red
        0xFFD81B60.toInt(), // pink
        0xFF3949AB.toInt(), // indigo
        0xFF6D4C41.toInt(), // brown
    )
    val DEFAULT_SEED_COLOR: Int = SEED_COLORS.first()
}
