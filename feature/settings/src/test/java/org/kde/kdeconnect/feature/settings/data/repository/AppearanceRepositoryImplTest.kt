/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.data.repository

import com.materialkolor.Contrast
import com.materialkolor.PaletteStyle as LibraryPaletteStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.designsystem.theme.ThemePreferences
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ColorSource
import org.kde.kdeconnect.feature.settings.domain.model.ColorSpecVersion
import org.kde.kdeconnect.feature.settings.domain.model.ContrastLevel
import org.kde.kdeconnect.feature.settings.domain.model.PaletteStyle
import org.kde.kdeconnect.feature.settings.domain.model.ThemeMode

class AppearanceRepositoryImplTest {

    private val preferences = MockSharedPreference()
    private val repository = AppearanceRepositoryImpl(preferences)

    private suspend fun appearance() = repository.observeAppearance().first()

    @Test
    fun startsWithTheDefaults() = runTest {
        assertEquals(
            Appearance(
                themeMode = ThemeMode.System,
                // The tests run as if on an Android without colors from the wallpaper
                colorSource = ColorSource.Custom,
                canUseWallpaper = false,
                seedColor = ThemePreferences.DEFAULT_SEED_COLOR,
                paletteStyle = PaletteStyle.TonalSpot,
                contrast = ContrastLevel.Default,
                colorSpec = ColorSpecVersion.Spec2021,
            ),
            appearance(),
        )
    }

    @Test
    fun savesOnlyWhatChanged() = runTest {
        repository.setAppearance(appearance().copy(themeMode = ThemeMode.Black))
        assertEquals(mapOf(ThemePreferences.KEY_APP_THEME to ThemePreferences.BLACK_MODE), preferences.all)
    }

    @Test
    fun readsBackWhatItSaves() = runTest {
        val appearance = appearance().copy(
            themeMode = ThemeMode.Dark,
            seedColor = 42,
            paletteStyle = PaletteStyle.FruitSalad,
            contrast = ContrastLevel.Reduced,
            colorSpec = ColorSpecVersion.Spec2025,
        )
        repository.setAppearance(appearance)
        assertEquals(appearance, appearance())
    }

    @Test
    fun theNamesAreTheOnesOfTheColorLibrary() {
        // They are saved by name, and the theme reads them with the types of the library
        assertEquals(
            LibraryPaletteStyle.entries.map { it.name }.toSet(),
            PaletteStyle.entries.map { it.name }.toSet(),
        )
        ContrastLevel.entries.forEach { Contrast.valueOf(it.name) }
    }

    @Test
    fun ignoresWhatItDoesNotKnow() = runTest {
        preferences.edit()
            .putString(ThemePreferences.KEY_APP_THEME, "?")
            .putString(ThemePreferences.KEY_PALETTE_STYLE, "?")
            .putString(ThemePreferences.KEY_CONTRAST, "?")
            .apply()
        val appearance = appearance()
        assertEquals(ThemeMode.System, appearance.themeMode)
        assertEquals(PaletteStyle.TonalSpot, appearance.paletteStyle)
        assertEquals(ContrastLevel.Default, appearance.contrast)
    }
}
