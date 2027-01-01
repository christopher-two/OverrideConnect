/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.data.repository

import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.designsystem.theme.ThemePreferences
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ColorSource
import org.kde.kdeconnect.feature.settings.domain.model.ColorSpecVersion
import org.kde.kdeconnect.feature.settings.domain.model.ContrastLevel
import org.kde.kdeconnect.feature.settings.domain.model.PaletteStyle
import org.kde.kdeconnect.feature.settings.domain.model.ThemeMode
import org.kde.kdeconnect.feature.settings.domain.repository.AppearanceRepository

class AppearanceRepositoryImpl(
    private val preferences: SharedPreferences,
) : AppearanceRepository {

    private val canUseWallpaper: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override fun observeAppearance(): Flow<Appearance> =
        preferences.observeKeys(ThemePreferences.THEME_KEYS).map { getAppearance() }.distinctUntilChanged()

    override fun setAppearance(appearance: Appearance) {
        val current = getAppearance()
        preferences.edit {
            if (appearance.themeMode != current.themeMode) {
                putString(ThemePreferences.KEY_APP_THEME, THEME_MODES.getValue(appearance.themeMode))
            }
            if (appearance.colorSource != current.colorSource) {
                putString(ThemePreferences.KEY_COLOR_SOURCE, COLOR_SOURCES.getValue(appearance.colorSource))
            }
            if (appearance.seedColor != current.seedColor) {
                putInt(ThemePreferences.KEY_SEED_COLOR, appearance.seedColor)
            }
            if (appearance.paletteStyle != current.paletteStyle) {
                putString(ThemePreferences.KEY_PALETTE_STYLE, appearance.paletteStyle.name)
            }
            if (appearance.contrast != current.contrast) {
                putString(ThemePreferences.KEY_CONTRAST, appearance.contrast.name)
            }
            if (appearance.colorSpec != current.colorSpec) {
                putString(ThemePreferences.KEY_SPEC_VERSION, COLOR_SPECS.getValue(appearance.colorSpec))
            }
        }
    }

    private fun getAppearance() = Appearance(
        themeMode = THEME_MODES.keyOf(read(ThemePreferences.KEY_APP_THEME, ThemePreferences.DEFAULT_MODE))
            ?: ThemeMode.System,
        colorSource = COLOR_SOURCES
            .keyOf(read(ThemePreferences.KEY_COLOR_SOURCE, ThemePreferences.DEFAULT_COLOR_SOURCE))
            ?.takeIf { canUseWallpaper }
            ?: ColorSource.Custom,
        canUseWallpaper = canUseWallpaper,
        seedColor = preferences.getInt(ThemePreferences.KEY_SEED_COLOR, ThemePreferences.DEFAULT_SEED_COLOR),
        paletteStyle = read(ThemePreferences.KEY_PALETTE_STYLE, ThemePreferences.DEFAULT_PALETTE_STYLE)
            .let { name -> PaletteStyle.entries.find { it.name == name } }
            ?: PaletteStyle.TonalSpot,
        contrast = read(ThemePreferences.KEY_CONTRAST, ThemePreferences.DEFAULT_CONTRAST)
            .let { name -> ContrastLevel.entries.find { it.name == name } }
            ?: ContrastLevel.Default,
        colorSpec = COLOR_SPECS.keyOf(read(ThemePreferences.KEY_SPEC_VERSION, ThemePreferences.DEFAULT_SPEC_VERSION))
            ?: ColorSpecVersion.Spec2025,
    )

    private fun read(key: String, default: String): String = preferences.getString(key, default) ?: default

    private fun <K> Map<K, String>.keyOf(value: String): K? = entries.find { it.value == value }?.key

    private companion object {
        val THEME_MODES = mapOf(
            ThemeMode.System to ThemePreferences.DEFAULT_MODE,
            ThemeMode.Light to ThemePreferences.LIGHT_MODE,
            ThemeMode.Dark to ThemePreferences.DARK_MODE,
            ThemeMode.Black to ThemePreferences.BLACK_MODE,
        )
        val COLOR_SOURCES = mapOf(
            ColorSource.Wallpaper to ThemePreferences.SOURCE_WALLPAPER,
            ColorSource.Custom to ThemePreferences.SOURCE_CUSTOM,
        )
        val COLOR_SPECS = mapOf(
            ColorSpecVersion.Spec2021 to ThemePreferences.SPEC_2021,
            ColorSpecVersion.Spec2025 to ThemePreferences.SPEC_2025,
        )
    }
}
