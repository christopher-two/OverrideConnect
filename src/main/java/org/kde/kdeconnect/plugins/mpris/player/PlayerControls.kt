/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import org.kde.kdeconnect.ui.compose.KdeThickSlider
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

private fun <T> bouncy() = spring<T>(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)

/** A button of the transport group: it swells while pressed, squeezing its neighbours. */
@Composable
private fun RowScope.GroupButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    restWeight: Float,
    corner: Dp,
    color: Color,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val weight by animateFloatAsState(if (pressed) 2.6f else restWeight, bouncy(), label = "weight")
    val radius by animateDpAsState(corner, bouncy(), label = "radius")
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(radius.coerceAtLeast(0.dp)),
        color = if (enabled) color else color.copy(alpha = 0.38f),
        contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
        interactionSource = source,
        modifier = Modifier
            .weight(weight.coerceAtLeast(0.1f))
            .fillMaxHeight()
            .semantics { contentDescription = label },
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

/** Play and pause drawn as two four-cornered pieces, so one turns into the other. */
@Composable
private fun PlayPauseGlyph(playing: Boolean, color: Color, modifier: Modifier = Modifier) {
    val t by animateFloatAsState(if (playing) 1f else 0f, bouncy(), label = "playPause")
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

@Composable
fun TransportGroup(
    playing: Boolean,
    showSkips: Boolean,
    previousEnabled: Boolean,
    playEnabled: Boolean,
    nextEnabled: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    previousLabel: String = stringResource(R.string.mpris_previous),
    nextLabel: String = stringResource(R.string.mpris_next),
    roundSides: Boolean = false,
    previousIcon: @Composable () -> Unit = { Icon(AppIcons.SkipPrevious, null, Modifier.size(30.dp)) },
    nextIcon: @Composable () -> Unit = { Icon(AppIcons.SkipNext, null, Modifier.size(30.dp)) },
) {
    val colors = MaterialTheme.colorScheme
    // The round shape moves from play to its neighbours when the music stops
    val playCorner = if (playing) 28.dp else 44.dp
    val sideCorner = if (roundSides) 56.dp else if (playing) 44.dp else 28.dp
    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showSkips) {
            GroupButton(
                previousLabel, onPrevious, previousEnabled, 1f, sideCorner,
                colors.secondaryContainer, colors.onSecondaryContainer, previousIcon,
            )
        }
        GroupButton(
            stringResource(if (playing) R.string.mpris_pause else R.string.mpris_play),
            onPlayPause, playEnabled, 1.9f, playCorner, colors.primary, colors.onPrimary,
        ) {
            PlayPauseGlyph(
                playing = playing,
                color = if (playEnabled) colors.onPrimary else colors.onPrimary.copy(alpha = 0.38f),
                modifier = Modifier.size(40.dp),
            )
        }
        if (showSkips) {
            GroupButton(
                nextLabel, onNext, nextEnabled, 1f, sideCorner,
                colors.secondaryContainer, colors.onSecondaryContainer, nextIcon,
            )
        }
    }
}

/** An extra action of the player. [checked] is null for plain buttons. */
data class PlayerAction(
    val icon: ImageVector,
    val label: String,
    val checked: Boolean? = null,
    val onLongClick: (() -> Unit)? = null,
    val longClickLabel: String? = null,
    val onClick: () -> Unit,
)

@Composable
fun ActionRow(actions: List<PlayerAction>, modifier: Modifier = Modifier, pillEnds: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        actions.forEachIndexed { index, action ->
            val on = action.checked == true
            // Toggles are pills that square off and fill in when they are on
            val corner by animateDpAsState(
                when (action.checked) {
                    null -> 12.dp
                    true -> 14.dp
                    false -> 24.dp
                },
                bouncy(),
                label = "corner",
            )
            val inner = corner.coerceAtLeast(0.dp)
            val start = if (pillEnds && index == 0) 26.dp else inner
            val end = if (pillEnds && index == actions.lastIndex) 26.dp else inner
            Surface(
                shape = RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start),
                color = if (on) colors.primary else colors.surfaceContainer,
                contentColor = if (on) colors.onPrimary else colors.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                // The click is inside, as the surface's own one knows nothing of long presses
                Box(
                    Modifier
                        .fillMaxSize()
                        .combinedClickable(
                            role = Role.Button,
                            onLongClickLabel = action.longClickLabel,
                            onLongClick = action.onLongClick,
                            onClick = action.onClick,
                        )
                        .semantics {
                            contentDescription = action.label
                            action.checked?.let { toggleableState = ToggleableState(it) }
                        },
                    contentAlignment = Alignment.Center,
                ) { Icon(action.icon, null) }
            }
        }
    }
}

/** The player's volume, and the way to the computer's own outputs. */
@Composable
fun VolumeRow(
    volume: Float?,
    onVolumeChange: (Float) -> Unit,
    onOpenOutputs: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val volumeLabel = stringResource(R.string.mpris_volume)
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (volume != null) {
            KdeThickSlider(
                value = volume,
                onValueChange = onVolumeChange,
                onValueChangeFinished = null,
                valueRange = 0f..100f,
                icon = AppIcons.VolumeUp,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = volumeLabel },
            )
        }
        if (onOpenOutputs != null) {
            val label = stringResource(R.string.mpris_computer_volume)
            Surface(
                onClick = onOpenOutputs,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = label },
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(AppIcons.Speaker, null) }
            }
        }
    }
}

/** A draggable position bar whose played part waves while the music plays. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WavySeekBar(
    position: () -> Long,
    length: Long,
    playing: Boolean,
    onSeeking: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val max = length.coerceAtLeast(1).toFloat()
    val state = remember(max) { SliderState(value = 0f, trackRange = 0f..max) }
    state.value = position().toFloat().coerceIn(0f, max)

    val amplitude by animateFloatAsState(if (playing) 4.5f else 0f, bouncy(), label = "amplitude")
    val phase = remember { Animatable(0f) }
    LaunchedEffect(playing) {
        if (playing) {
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
                    .clip(RoundedCornerShape(4.dp))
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
