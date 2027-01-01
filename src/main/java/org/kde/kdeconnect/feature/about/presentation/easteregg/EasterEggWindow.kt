/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.easteregg

import android.content.pm.ActivityInfo
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat

/** Keeps the screen from turning, as the icon already does. */
@Composable
internal fun KeepScreenUpright() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_NOSENSOR
        onDispose {
            // Asking for it can turn the screen, and releasing it while that happens would turn it back
            if (!activity.isChangingConfigurations) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }
}

/** The background is the inverse of the one of the app, and the system bars have to be seen on it. */
@Composable
internal fun InvertSystemBars() {
    val window = LocalActivity.current?.window ?: return
    val isBackgroundLight = MaterialTheme.colorScheme.inverseSurface.luminance() > 0.5f
    LaunchedEffect(window, isBackgroundLight) { window.setLightSystemBars(isBackgroundLight) }
    DisposableEffect(window, isBackgroundLight) {
        onDispose { window.setLightSystemBars(!isBackgroundLight) }
    }
}

private fun Window.setLightSystemBars(isLight: Boolean) {
    WindowCompat.getInsetsController(this, decorView).apply {
        isAppearanceLightStatusBars = isLight
        isAppearanceLightNavigationBars = isLight
    }
}
