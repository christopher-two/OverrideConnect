/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.easteregg

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme

/** An icon that stays upright when the phone is turned. Holding it down changes it. */
@Composable
fun EasterEggScreen() {
    val tilt = rememberDeviceTilt()
    val rotation by animateFloatAsState(
        targetValue = tilt ?: 0f,
        animationSpec = tween(durationMillis = 300),
        label = "rotation",
    )
    var icon by remember { mutableStateOf(AppIcons.AutoAwesome) }

    KeepScreenUpright()
    InvertSystemBars()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.inverseSurface)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { icon = easterEggIcons.random() })
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .size(396.dp)
                    .rotate(rotation),
            )
            if (tilt != null) {
                Text(
                    text = "${tilt.toInt()}°",
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                )
            }
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun EasterEggPreview() {
    KdeTheme { EasterEggScreen() }
}
