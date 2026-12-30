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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import org.kde.kdeconnect.ui.ThemeUtil
import org.kde.kdeconnect.helpers.DefaultPreferences

@Composable
fun KdeTheme(context: Context = LocalContext.current, content: @Composable () -> Unit) {
    val preferences = remember(context) { DefaultPreferences.get(context) }
    var themePreference by remember(preferences) {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE)
                ?: ThemeUtil.DEFAULT_MODE
        )
    }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == null || key == ThemeUtil.KEY_APP_THEME) {
                themePreference = sharedPreferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE)
                    ?: ThemeUtil.DEFAULT_MODE
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val darkTheme = when (themePreference) {
        ThemeUtil.LIGHT_MODE -> false
        ThemeUtil.DARK_MODE, ThemeUtil.BLACK_MODE -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) darkColorScheme() else lightColorScheme()
    }.let { scheme ->
        if (themePreference == ThemeUtil.BLACK_MODE) {
            scheme.copy(background = Color.Black, surface = Color.Black)
        } else {
            scheme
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

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
