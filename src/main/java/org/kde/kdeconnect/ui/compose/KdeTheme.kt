/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.materialkolor.Contrast
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import org.kde.kdeconnect.ui.ThemeUtil
import org.kde.kdeconnect.helpers.DefaultPreferences

/** Snapshot of the theme-related preferences. */
private data class ThemeSettings(
    val mode: String,
    val useWallpaper: Boolean,
    val seedColor: Int,
    val paletteStyle: PaletteStyle,
    val contrast: Contrast,
    val specVersion: ColorSpec.SpecVersion,
)

private fun readThemeSettings(preferences: SharedPreferences): ThemeSettings {
    val sdkSupportsWallpaper = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val source = preferences.getString(ThemeUtil.KEY_COLOR_SOURCE, ThemeUtil.DEFAULT_COLOR_SOURCE)
        ?: ThemeUtil.DEFAULT_COLOR_SOURCE
    return ThemeSettings(
        mode = preferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE) ?: ThemeUtil.DEFAULT_MODE,
        useWallpaper = sdkSupportsWallpaper && source == ThemeUtil.SOURCE_WALLPAPER,
        seedColor = preferences.getInt(ThemeUtil.KEY_SEED_COLOR, ThemeUtil.DEFAULT_SEED_COLOR),
        paletteStyle = runCatching {
            PaletteStyle.valueOf(
                preferences.getString(ThemeUtil.KEY_PALETTE_STYLE, ThemeUtil.DEFAULT_PALETTE_STYLE)
                    ?: ThemeUtil.DEFAULT_PALETTE_STYLE
            )
        }.getOrDefault(PaletteStyle.TonalSpot),
        contrast = runCatching {
            Contrast.valueOf(
                preferences.getString(ThemeUtil.KEY_CONTRAST, ThemeUtil.DEFAULT_CONTRAST)
                    ?: ThemeUtil.DEFAULT_CONTRAST
            )
        }.getOrDefault(Contrast.Default),
        specVersion = if (
            preferences.getString(ThemeUtil.KEY_SPEC_VERSION, ThemeUtil.DEFAULT_SPEC_VERSION) == ThemeUtil.SPEC_2021
        ) {
            ColorSpec.SpecVersion.SPEC_2021
        } else {
            ColorSpec.SpecVersion.SPEC_2025
        },
    )
}

/**
 * The app theme re-seeded with [seed], such as the main color of a cover. It keeps the app's light,
 * dark or black mode and contrast, and fades from one seed to the next. [black] forces the black
 * scheme, for watching in the dark.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CoverTheme(seed: Color, black: Boolean = false, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val settings = remember(context) { readThemeSettings(DefaultPreferences.get(context)) }
    val current = MaterialTheme.colorScheme
    val darkTheme = current.background.luminance() < 0.5f
    DynamicMaterialExpressiveTheme(
        seedColor = seed,
        motionScheme = MotionScheme.expressive(),
        isDark = darkTheme || black,
        isAmoled = black || (settings.mode == ThemeUtil.BLACK_MODE && darkTheme),
        style = PaletteStyle.TonalSpot,
        contrastLevel = settings.contrast.value,
        specVersion = settings.specVersion,
        animate = true,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeTheme(context: Context = LocalContext.current, content: @Composable () -> Unit) {
    val preferences = remember(context) { DefaultPreferences.get(context) }
    var settings by remember(preferences) { mutableStateOf(readThemeSettings(preferences)) }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == null || key in ThemeUtil.THEME_KEYS) {
                settings = readThemeSettings(sharedPreferences)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val darkTheme = when (settings.mode) {
        ThemeUtil.LIGHT_MODE -> false
        ThemeUtil.DARK_MODE, ThemeUtil.BLACK_MODE -> true
        else -> isSystemInDarkTheme()
    }
    val isBlack = settings.mode == ThemeUtil.BLACK_MODE

    // Always remembered (cheap when inputs are unchanged); only used when the source is custom.
    val seedScheme = rememberDynamicColorScheme(
        seedColor = Color(settings.seedColor),
        isDark = darkTheme,
        isAmoled = isBlack && darkTheme,
        style = settings.paletteStyle,
        contrastLevel = settings.contrast.value,
        specVersion = settings.specVersion,
    )

    val baseScheme: ColorScheme = when {
        settings.useWallpaper && darkTheme -> dynamicDarkColorScheme(context)
        settings.useWallpaper -> dynamicLightColorScheme(context)
        else -> seedScheme
    }

    val colorScheme = baseScheme.let { scheme ->
        // Tinted screen background; cards/groups paint surfaceBright on top of it.
        if (isBlack) {
            scheme.copy(background = scheme.scrim, surface = scheme.scrim)
        } else {
            scheme.copy(background = scheme.surfaceContainer, surface = scheme.surfaceContainer)
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
