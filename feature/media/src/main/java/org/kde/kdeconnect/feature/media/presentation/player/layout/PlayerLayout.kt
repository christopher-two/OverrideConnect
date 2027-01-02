/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

/**
 * Places the parts of the player, gliding from the [closed] frames to the [opened] ones as
 * [openness] goes from 0 to 1. It is read while measuring, so the animation doesn't recompose.
 */
@Composable
fun PlayerLayout(
    closed: PlayerFrames,
    opened: PlayerFrames,
    openness: () -> Float,
    halo: @Composable () -> Unit,
    cover: @Composable () -> Unit,
    title: @Composable () -> Unit,
    progress: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    secondary: @Composable () -> Unit,
    volume: @Composable () -> Unit,
    lyrics: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slots = listOf(halo, cover, title, progress, transport, secondary, volume, lyrics)
    Layout(
        contents = slots.map { slot -> @Composable { Box(propagateMinConstraints = true) { slot() } } },
        modifier = modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val t = openness()
        val coverFrame = closed.cover.lerpTo(opened.cover, t)
        val inflate = coverFrame.width * 0.053f
        val frames = listOf(
            Frame(coverFrame.x - inflate, coverFrame.y - inflate, coverFrame.width + 2 * inflate, coverFrame.height + 2 * inflate),
            coverFrame,
            closed.title.lerpTo(opened.title, t),
            closed.progress.lerpTo(opened.progress, t),
            closed.transport.lerpTo(opened.transport, t),
            closed.secondary,
            closed.volume,
            closed.lyrics.lerpTo(opened.lyrics, t),
        )
        // The extra rows fade away as the lyrics take their place
        val extrasAlpha = (1 - 2 * t).coerceIn(0f, 1f)
        val alphas = listOf(1f, 1f, 1f, 1f, 1f, extrasAlpha, extrasAlpha, 1f)

        val placeables = measurables.mapIndexed { index, measurable ->
            val frame = frames[index]
            measurable.single().measure(
                Constraints.fixed(
                    frame.width.dp.roundToPx().coerceAtLeast(0),
                    frame.height.dp.roundToPx().coerceAtLeast(0),
                )
            )
        }
        val height = lerp(closed.contentHeight, opened.contentHeight, t.coerceIn(0f, 1f)).dp.roundToPx()
        layout(constraints.maxWidth, height) {
            placeables.forEachIndexed { index, placeable ->
                val frame = frames[index]
                // Something invisible must not be placed, or it would still take taps
                if (alphas[index] > 0.01f) {
                    placeable.placeWithLayer(frame.x.dp.toPx().roundToInt(), frame.y.dp.toPx().roundToInt()) {
                        alpha = alphas[index]
                    }
                }
            }
        }
    }
}
