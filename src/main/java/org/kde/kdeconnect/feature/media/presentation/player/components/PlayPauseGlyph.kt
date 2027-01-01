/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import org.kde.kdeconnect.feature.media.presentation.shapes.lerpOutline

/** Play and pause drawn as two four-cornered pieces, so one turns into the other. */
@Composable
internal fun PlayPauseGlyph(isPlaying: Boolean, color: Color, modifier: Modifier = Modifier) {
    val t by animateFloatAsState(if (isPlaying) 1f else 0f, bouncySpring(), label = "playPause")
    val play = remember {
        listOf(
            floatArrayOf(24f, 12f, 55f, 31f, 55f, 69f, 24f, 88f),
            floatArrayOf(54f, 30.4f, 86f, 50f, 86f, 50f, 54f, 69.6f),
        )
    }
    val pause = remember {
        listOf(
            floatArrayOf(18f, 16f, 40f, 16f, 40f, 84f, 18f, 84f),
            floatArrayOf(60f, 16f, 82f, 16f, 82f, 84f, 60f, 84f),
        )
    }
    Canvas(modifier) {
        for (piece in 0..1) {
            val points = lerpOutline(play[piece], pause[piece], t)
            val path = Path()
            for (i in 0 until 4) {
                val x = points[2 * i] / 100f * size.width
                val y = points[2 * i + 1] / 100f * size.height
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color)
        }
    }
}
