/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.PaletteStyle
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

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
        isAmoled = black || (settings.mode == ThemePreferences.BLACK_MODE && darkTheme),
        style = PaletteStyle.TonalSpot,
        contrastLevel = settings.contrast.value,
        specVersion = settings.specVersion,
        animate = true,
        content = content,
    )
}
