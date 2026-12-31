/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import org.kde.kdeconnect.plugins.mpris.durationToProgress
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

/** How far a drag across the whole picture moves through the video, at most. */
private const val SEEK_SPAN_MS = 300_000L

private enum class DragAxis { Undecided, Seek, Volume }

/**
 * The picture of the video, which is also a touch surface: a double tap on either side jumps,
 * dragging sideways looks for a moment and dragging up or down changes the volume.
 */
@Composable
internal fun VideoStage(
    ui: VideoUi,
    actions: VideoActions,
    position: () -> Long,
    corner: Int,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {},
    /** False for [content] that isn't a picture, which mustn't shrink or round off when paused. */
    framed: Boolean = true,
    content: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val currentUi by rememberUpdatedState(ui)
    val currentActions by rememberUpdatedState(actions)
    val currentPosition by rememberUpdatedState(position)
    val currentTap by rememberUpdatedState(onTap)

    // Where a drag would leave the video, while it lasts
    var target by remember { mutableStateOf<Long?>(null) }
    var origin by remember { mutableLongStateOf(0L) }
    var volume by remember { mutableStateOf<Int?>(null) }
    // Which side a double tap jumped to, and a count so that the next one starts over
    var jumpedForward by remember { mutableStateOf<Boolean?>(null) }
    var jumps by remember { mutableIntStateOf(0) }
    LaunchedEffect(jumps) {
        delay(600)
        jumpedForward = null
    }

    // A paused video shrinks a little and rounds off
    val full = ui.playing || !framed
    val radius by animateDpAsState(if (full) corner.dp else 48.dp, spring(0.6f, 300f), label = "corner")
    val scale by animateFloatAsState(if (full) 1f else 0.96f, spring(0.6f, 200f), label = "scale")
    val gestureLabel = stringResource(R.string.mpris_gesture_area)

    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shape = RoundedCornerShape(radius.coerceAtLeast(0.dp))
                clip = true
            }
            .semantics { contentDescription = gestureLabel }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { currentTap() },
                    onDoubleTap = { offset ->
                        if (currentUi.seekable) {
                            val forward = offset.x >= size.width / 2
                            currentActions.onStep(forward)
                            jumpedForward = forward
                            jumps++
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                var axis = DragAxis.Undecided
                var total = Offset.Zero
                var startVolume = 0f
                fun finish(commit: Boolean) {
                    val moment = target
                    if (commit && moment != null) currentActions.onSeekTo(moment)
                    target = null
                    volume = null
                }
                detectDragGestures(
                    onDragStart = {
                        axis = DragAxis.Undecided
                        total = Offset.Zero
                        origin = currentPosition()
                        startVolume = currentUi.volume ?: 0f
                    },
                    onDragEnd = { finish(commit = true) },
                    onDragCancel = { finish(commit = false) },
                ) { change, amount ->
                    change.consume()
                    total += amount
                    if (axis == DragAxis.Undecided) {
                        axis = if (abs(total.x) > abs(total.y)) DragAxis.Seek else DragAxis.Volume
                    }
                    if (axis == DragAxis.Seek && currentUi.seekable) {
                        val span = minOf(SEEK_SPAN_MS, currentUi.length)
                        target = (origin + (total.x / size.width * span).toLong()).coerceIn(0, currentUi.length)
                    }
                    if (axis == DragAxis.Volume && currentUi.volume != null) {
                        val value = (startVolume - total.y / size.height * 100).coerceIn(0f, 100f).roundToInt()
                        if (value != volume) {
                            volume = value
                            currentActions.onVolume(value.toFloat())
                        }
                    }
                }
            }
    ) {
        if (content != null) content() else VideoPicture(ui.art, ui.title.quality)

        target?.let { SeekPreview(it, it - origin) }
        jumpedForward?.let { forward -> JumpFlash(forward, ui.stepSeconds) }
        volume?.let { value ->
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(14.dp)
                    .width(36.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceContainerHighest.copy(alpha = 0.85f)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(value / 100f)
                        .background(colors.primary)
                )
                Icon(
                    AppIcons.VolumeUp,
                    null,
                    Modifier
                        .padding(bottom = 8.dp)
                        .size(18.dp),
                    tint = if (value > 10) colors.onPrimary else colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun VideoPicture(art: Bitmap?, quality: String?) {
    val colors = MaterialTheme.colorScheme
    Crossfade(art, animationSpec = tween(400), label = "picture") { picture ->
        if (picture != null) {
            // Only pictures shaped like a screen are cropped to it, others are shown whole
            val shape = picture.width.toFloat() / picture.height
            Image(
                bitmap = picture.asImageBitmap(),
                contentDescription = null,
                contentScale = if (shape in 1.6f..1.95f) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.surfaceContainer),
            )
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(colors.primaryContainer),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                Icon(AppIcons.Movie, null, Modifier.size(56.dp), tint = colors.onPrimaryContainer)
                if (quality != null) {
                    Text(quality, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = colors.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun BoxScope.SeekPreview(moment: Long, delta: Long) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .matchParentSize()
            .background(colors.surface.copy(alpha = 0.75f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(durationToProgress(moment), fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface)
        Text(
            (if (delta >= 0) "+" else "−") + durationToProgress(abs(delta)),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.primary,
        )
    }
}

@Composable
private fun BoxScope.JumpFlash(forward: Boolean, seconds: Int) {
    val colors = MaterialTheme.colorScheme
    val round = 999.dp
    Box(
        Modifier
            .align(if (forward) Alignment.CenterEnd else Alignment.CenterStart)
            .fillMaxWidth(0.44f)
            .fillMaxHeight()
            .clip(
                if (forward) RoundedCornerShape(topStart = round, bottomStart = round)
                else RoundedCornerShape(topEnd = round, bottomEnd = round)
            )
            .background(colors.surface.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            (if (forward) "+" else "−") + stringResource(R.string.mpris_seconds, seconds),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
        )
    }
}

/** The picture's colors spilling around it. Blurring needs Android 12, older ones go without. */
@Composable
internal fun VideoGlow(art: Bitmap?, alpha: Float, modifier: Modifier = Modifier) {
    if (art == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    Image(
        bitmap = art.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = alpha,
        // Taller than the picture, so that the light reaches well above and below it
        modifier = modifier
            .graphicsLayer { scaleY = 1.2f }
            .blur(56.dp, BlurredEdgeTreatment.Unbounded),
    )
}
