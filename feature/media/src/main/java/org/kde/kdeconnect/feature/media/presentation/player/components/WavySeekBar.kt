/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.media.R

/** A draggable position bar whose played part waves while the music plays. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WavySeekBar(
    position: () -> Long,
    length: Long,
    isPlaying: Boolean,
    onSeeking: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val max = length.coerceAtLeast(1).toFloat()
    val state = remember(max) { SliderState(value = 0f, trackRange = 0f..max) }
    state.value = position().toFloat().coerceIn(0f, max)

    val amplitude by animateFloatAsState(if (isPlaying) 4.5f else 0f, bouncySpring(), label = "amplitude")
    val phase = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            phase.snapTo(0f)
            phase.animateTo(1f, infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart))
        }
    }

    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceContainerHighest
    val label = stringResource(R.string.mpris_position)
    Slider(
        state = state,
        onValueChange = onSeeking,
        onValueChangeFinished = onSeekFinished,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        thumb = {
            Box(
                Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .clip(ShapeTokens.pill)
                    .background(active)
            )
        },
        track = { sliderState ->
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            ) {
                val middle = size.height / 2
                val end = size.width * sliderState.coercedValueAsFraction
                val wavelength = 28.dp.toPx()
                val height = amplitude.dp.toPx()
                fun waveY(x: Float) = middle - height * sin(2 * PI.toFloat() * (x / wavelength + phase.value))
                val path = Path().apply {
                    moveTo(0f, waveY(0f))
                    var x = 0f
                    while (x < end) {
                        x = minOf(x + 2.dp.toPx(), end)
                        lineTo(x, waveY(x))
                    }
                }
                if (end > 0f) drawPath(path, active, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                val restStart = end + 8.dp.toPx()
                if (restStart < size.width) {
                    drawLine(
                        inactive,
                        start = Offset(restStart, middle),
                        end = Offset(size.width, middle),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        },
    )
}
