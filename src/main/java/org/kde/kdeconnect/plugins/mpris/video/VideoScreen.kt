/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import org.kde.kdeconnect.plugins.mpris.durationToProgress
import org.kde.kdeconnect.plugins.mpris.player.ActionRow
import org.kde.kdeconnect.plugins.mpris.player.PlayerAction
import org.kde.kdeconnect.plugins.mpris.player.TransportGroup
import org.kde.kdeconnect.plugins.mpris.player.VolumeRow
import org.kde.kdeconnect.plugins.mpris.player.WavySeekBar
import org.kde.kdeconnect.plugins.mpris.player.isWidePlayer
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

/** What the video screens show. Times are in milliseconds. */
internal data class VideoUi(
    val title: MediaTitle,
    val source: String,
    val art: Bitmap?,
    val playing: Boolean,
    val length: Long,
    val seekable: Boolean,
    val rate: Double,
    val volume: Float?,
    val stepSeconds: Int,
    val previousEnabled: Boolean,
    val playEnabled: Boolean,
    val nextEnabled: Boolean,
    val subtitlesOn: Boolean,
    val fullscreenOn: Boolean,
)

/** What can be done from them. The nullable ones are only offered when they can work. */
internal data class VideoActions(
    val onPlayPause: () -> Unit,
    val onStep: (forward: Boolean) -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onVolume: (Float) -> Unit,
    val onOpenOutputs: (() -> Unit)?,
    val onSubtitles: (() -> Unit)?,
    val onFullscreen: (() -> Unit)?,
    val onFixSubtitles: () -> Unit,
    val onFixFullscreen: () -> Unit,
    val onContinueHere: (() -> Unit)?,
    val onCinema: () -> Unit,
)

/**
 * The media remote for a video: its picture, how long is left and controls made for jumping. It
 * reaches up behind the top bar, [topInset] tall, so that the picture's glow isn't cut by it.
 */
@Composable
internal fun VideoScreen(
    ui: VideoUi,
    actions: VideoActions,
    position: () -> Long,
    modifier: Modifier = Modifier,
    pictureModifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    scroll: ScrollState = rememberScrollState(),
    sideScroll: ScrollState = rememberScrollState(),
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = maxHeight - topInset
        if (isWidePlayer(maxWidth.value, height.value)) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(scroll)
                        .padding(top = topInset + 16.dp, bottom = 16.dp),
                ) {
                    Picture(ui, actions, position, pictureModifier, maxHeight = height - 232.dp, corner = 32)
                    Spacer(Modifier.height(24.dp))
                    Heading(ui, size = 30)
                    Spacer(Modifier.height(16.dp))
                    Seek(ui, actions, position)
                    Hint(ui)
                }
                Column(
                    Modifier
                        .width(360.dp)
                        .fillMaxHeight()
                        .verticalScroll(sideScroll)
                        .padding(top = topInset + 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (ui.length > 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            TimeLeft(ui, position, Modifier.fillMaxWidth().height(100.dp), 44, RoundedCornerShape(28.dp, 28.dp, 8.dp, 8.dp))
                            EndTime(ui, position, Modifier.fillMaxWidth().height(100.dp), 44, RoundedCornerShape(8.dp, 8.dp, 28.dp, 28.dp))
                        }
                    }
                    Transport(ui, actions, Modifier.height(112.dp))
                    Extras(ui, actions)
                    Volume(ui, actions)
                }
            }
        } else {
            // Short windows get smaller parts, so that the controls don't end up below the fold
            val compact = height < 720.dp
            val gap = if (compact) 8.dp else 12.dp
            val tileHeight = if (compact) 64.dp else 80.dp
            val tileSize = if (compact) 22 else 28
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp)
                    .padding(top = topInset + if (compact) 4.dp else 8.dp, bottom = if (compact) 4.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(gap)) {
                    Picture(
                        ui, actions, position, pictureModifier,
                        maxHeight = height * if (compact) 0.34f else 0.42f,
                        corner = 24,
                    )
                    Heading(ui, size = if (compact) 19 else 23)
                    if (ui.length > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val tile = Modifier.weight(1f).height(tileHeight)
                            TimeLeft(ui, position, tile, tileSize, RoundedCornerShape(24.dp, 8.dp, 8.dp, 24.dp))
                            EndTime(ui, position, tile, tileSize, RoundedCornerShape(8.dp, 24.dp, 24.dp, 8.dp))
                        }
                    }
                    Seek(ui, actions, position)
                    Transport(ui, actions, Modifier.height(if (compact) 64.dp else 88.dp))
                    Extras(ui, actions)
                    Volume(ui, actions)
                    if (!compact) Hint(ui)
                }
            }
        }
    }
}

/** The picture, as wide as it can be without growing taller than [maxHeight]. */
@Composable
private fun ColumnScope.Picture(
    ui: VideoUi,
    actions: VideoActions,
    position: () -> Long,
    modifier: Modifier,
    maxHeight: Dp,
    corner: Int,
) {
    Box(
        Modifier
            .align(Alignment.CenterHorizontally)
            .widthIn(max = maxHeight.coerceAtLeast(160.dp) * 16 / 9)
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
    ) {
        VideoGlow(
            ui.art,
            alpha = if (ui.playing) 0.55f else 0.3f,
            modifier = Modifier.fillMaxSize(),
        )
        VideoStage(ui, actions, position, corner, modifier.fillMaxSize())
    }
}

@Composable
internal fun Heading(ui: VideoUi, size: Int, centered: Boolean = false, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    val align = if (centered) TextAlign.Center else TextAlign.Start
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            ui.title.name,
            fontSize = size.sp,
            lineHeight = (size * 1.2f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            ui.source,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun VideoUi.timeLeft(position: Long): Long = (length - position).coerceIn(0, length.coerceAtLeast(0))

@Composable
private fun TimeLeft(ui: VideoUi, position: () -> Long, modifier: Modifier, size: Int, shape: RoundedCornerShape) {
    val colors = MaterialTheme.colorScheme
    Tile(
        label = stringResource(R.string.mpris_time_left),
        value = durationToProgress((ui.timeLeft(position()) / ui.rate).toLong()),
        size = size,
        shape = shape,
        container = colors.primaryContainer,
        content = colors.onPrimaryContainer,
        modifier = modifier,
    )
}

@Composable
private fun EndTime(ui: VideoUi, position: () -> Long, modifier: Modifier, size: Int, shape: RoundedCornerShape) {
    val context = LocalContext.current
    val format = remember(context) { DateFormat.getTimeFormat(context) }
    val end = System.currentTimeMillis() + (ui.timeLeft(position()) / ui.rate).toLong()
    val colors = MaterialTheme.colorScheme
    Tile(
        label = stringResource(R.string.mpris_ends_at),
        value = format.format(Date(end)),
        size = size,
        shape = shape,
        container = colors.surfaceContainer,
        content = colors.onSurface,
        modifier = modifier,
    )
}

@Composable
private fun Tile(
    label: String,
    value: String,
    size: Int,
    shape: RoundedCornerShape,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
) {
    Column(
        modifier
            .background(container, shape)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(label.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = content, maxLines = 1)
        Text(
            value,
            // Digits of the same width keep the numbers still while they count
            style = TextStyle(fontFeatureSettings = "tnum"),
            fontSize = size.sp,
            lineHeight = (size * 1.15f).sp,
            fontWeight = FontWeight.Black,
            color = content,
            maxLines = 1,
        )
    }
}

/** The position bar with the elapsed and total time under it. */
@Composable
internal fun Seek(ui: VideoUi, actions: VideoActions, position: () -> Long, waves: Boolean = true) {
    if (!ui.seekable) return
    var dragging by remember { mutableStateOf(false) }
    var dragged by remember { mutableFloatStateOf(0f) }
    val shown = { if (dragging) dragged.toLong() else position() }
    Column(Modifier.fillMaxWidth()) {
        WavySeekBar(
            position = shown,
            length = ui.length,
            playing = ui.playing && waves,
            onSeeking = {
                dragging = true
                dragged = it
            },
            onSeekFinished = {
                actions.onSeekTo(dragged.toLong())
                dragging = false
            },
            modifier = Modifier.height(32.dp),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
            val color = MaterialTheme.colorScheme.onSurfaceVariant
            Text(durationToProgress(shown().coerceIn(0, ui.length)), style = style, color = color)
            Text(durationToProgress(ui.length), style = style, color = color)
        }
    }
}

/** Play, with a jump back and a jump forward on its sides. */
@Composable
private fun Transport(ui: VideoUi, actions: VideoActions, modifier: Modifier) {
    TransportGroup(
        playing = ui.playing,
        showSkips = ui.seekable,
        previousEnabled = ui.seekable,
        playEnabled = ui.playEnabled,
        nextEnabled = ui.seekable,
        onPrevious = { actions.onStep(false) },
        onPlayPause = actions.onPlayPause,
        onNext = { actions.onStep(true) },
        modifier = modifier,
        previousLabel = stringResource(R.string.mpris_step_back, ui.stepSeconds),
        nextLabel = stringResource(R.string.mpris_step_forward, ui.stepSeconds),
        roundSides = true,
        previousIcon = { StepGlyph(ui.stepSeconds, forward = false, MaterialTheme.colorScheme.onSecondaryContainer) },
        nextIcon = { StepGlyph(ui.stepSeconds, forward = true, MaterialTheme.colorScheme.onSecondaryContainer) },
    )
}

/** A turning arrow with the seconds it jumps inside. */
@Composable
internal fun StepGlyph(seconds: Int, forward: Boolean, color: androidx.compose.ui.graphics.Color) {
    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = if (forward) -1f else 1f }
        ) {
            val stroke = 3.dp.toPx()
            val inset = stroke * 1.5f
            val radius = size.width / 2 - inset
            // Open at the top left, where the arrow head sits
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(radius * 2, radius * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            val top = Offset(size.width / 2, inset)
            val head = Path().apply {
                moveTo(top.x + stroke, top.y - stroke * 1.6f)
                lineTo(top.x - stroke * 1.4f, top.y)
                lineTo(top.x + stroke, top.y + stroke * 1.6f)
                close()
            }
            drawPath(head, color)
        }
        Text(seconds.toString(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = color)
    }
}

/** The previous and next videos, the keys for the computer, and the cinema mode. */
@Composable
private fun Extras(ui: VideoUi, actions: VideoActions) {
    // Subtitles and full screen show what was asked for from here, which a long press corrects
    val fix = stringResource(R.string.mpris_fix_mark)
    val list = listOfNotNull(
        PlayerAction(AppIcons.SkipPrevious, stringResource(R.string.mpris_previous_video)) { actions.onPrevious() }
            .takeIf { ui.previousEnabled },
        actions.onSubtitles?.let { send ->
            PlayerAction(
                icon = AppIcons.ClosedCaption,
                label = stringResource(R.string.mpris_subtitles),
                checked = ui.subtitlesOn,
                onLongClick = actions.onFixSubtitles,
                longClickLabel = fix,
                onClick = send,
            )
        },
        actions.onFullscreen?.let { send ->
            PlayerAction(
                icon = if (ui.fullscreenOn) AppIcons.FullscreenExit else AppIcons.Fullscreen,
                label = stringResource(
                    if (ui.fullscreenOn) R.string.mpris_fullscreen_exit else R.string.mpris_fullscreen
                ),
                checked = ui.fullscreenOn,
                onLongClick = actions.onFixFullscreen,
                longClickLabel = fix,
                onClick = send,
            )
        },
        actions.onContinueHere?.let { PlayerAction(AppIcons.Phonelink, stringResource(R.string.mpris_open_url), onClick = it) },
        PlayerAction(AppIcons.Bedtime, stringResource(R.string.mpris_cinema_mode), onClick = actions.onCinema),
        PlayerAction(AppIcons.SkipNext, stringResource(R.string.mpris_next_video)) { actions.onNext() }
            .takeIf { ui.nextEnabled },
    )
    ActionRow(list, Modifier.height(52.dp), pillEnds = true)
}

@Composable
private fun Volume(ui: VideoUi, actions: VideoActions) {
    if (ui.volume == null && actions.onOpenOutputs == null) return
    Box(Modifier.fillMaxWidth().height(44.dp)) {
        VolumeRow(volume = ui.volume, onVolumeChange = actions.onVolume, onOpenOutputs = actions.onOpenOutputs)
    }
}

@Composable
private fun Hint(ui: VideoUi) {
    val text = when {
        ui.seekable && ui.volume != null -> stringResource(R.string.mpris_gesture_hint, ui.stepSeconds)
        ui.seekable -> stringResource(R.string.mpris_gesture_hint_seek, ui.stepSeconds)
        ui.volume != null -> stringResource(R.string.mpris_gesture_hint_volume)
        else -> return
    }
    Text(
        text,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
}
