/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.materialkolor.rememberDynamicColorScheme
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeTheme(context: Context = LocalContext.current, content: @Composable () -> Unit) {
    val preferences = remember(context) { DefaultPreferences.get(context) }
    var settings by remember(preferences) { mutableStateOf(readThemeSettings(preferences)) }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == null || key in ThemePreferences.THEME_KEYS) {
                settings = readThemeSettings(sharedPreferences)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val darkTheme = when (settings.mode) {
        ThemePreferences.LIGHT_MODE -> false
        ThemePreferences.DARK_MODE, ThemePreferences.BLACK_MODE -> true
        else -> isSystemInDarkTheme()
    }
    val isBlack = settings.mode == ThemePreferences.BLACK_MODE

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
        // useWallpaper is already false below Android 12, but lint can only see the check if it is made here
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.useWallpaper ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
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
