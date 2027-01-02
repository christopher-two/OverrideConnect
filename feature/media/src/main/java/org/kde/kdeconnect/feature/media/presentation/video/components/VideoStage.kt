/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi
import org.kde.kdeconnect.feature.media.presentation.video.gestures.VideoGestureState
import org.kde.kdeconnect.feature.media.presentation.video.stepAction

/**
 * The picture of the video, which is a remote by itself: dragging sideways moves through it, dragging up and down
 * changes the volume, and a double tap jumps back or forward.
 *
 * @param isFramed false for [content] that isn't a picture, which mustn't shrink or round off when paused
 */
@Composable
internal fun VideoStage(
    video: VideoUi,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
    corner: Dp = 0.dp,
    isFramed: Boolean = true,
    onTap: () -> Unit = {},
    content: @Composable () -> Unit = { VideoPicture(video.picture, video.title.quality) },
) {
    val currentVideo by rememberUpdatedState(video)
    val currentPosition by rememberUpdatedState(position)
    val currentOnAction by rememberUpdatedState(onAction)
    val currentOnTap by rememberUpdatedState(onTap)
    val gesture = remember { VideoGestureState() }

    // Which side a double tap jumped to, and a count so that the next one starts over
    var isLastJumpForward by remember { mutableStateOf<Boolean?>(null) }
    var jumps by remember { mutableIntStateOf(0) }
    LaunchedEffect(jumps) {
        delay(JUMP_SHOWN_MS)
        isLastJumpForward = null
    }

    // A paused video shrinks a little and rounds off
    val isFull = video.isPlaying || !isFramed
    val radius by animateDpAsState(if (isFull) corner else 48.dp, spring(0.6f, 300f), label = "corner")
    val scale by animateFloatAsState(if (isFull) 1f else 0.96f, spring(0.6f, 200f), label = "scale")
    val gestureLabel = stringResource(R.string.mpris_gesture_area)

    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                // Its radius moves, so it can't be one of the fixed ones
                shape = RoundedCornerShape(radius.coerceAtLeast(0.dp))
                clip = true
            }
            .semantics { contentDescription = gestureLabel }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { currentOnTap() },
                    onDoubleTap = { offset ->
                        if (currentVideo.canSeek) {
                            val isForward = offset.x >= size.width / 2
                            currentOnAction(currentVideo.stepAction(isForward))
                            isLastJumpForward = isForward
                            jumps++
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { gesture.startDrag(currentPosition(), currentVideo.volume) },
                    onDragEnd = {
                        gesture.endDrag()?.let { currentOnAction(PlayerAction.Send(PlayerCommand.SeekTo(it))) }
                    },
                    onDragCancel = { gesture.cancelDrag() },
                ) { change, amount ->
                    change.consume()
                    gesture.drag(amount, size, currentVideo)
                        ?.let { currentOnAction(PlayerAction.Send(PlayerCommand.SetVolume(it))) }
                }
            }
    ) {
        content()
        gesture.target?.let { SeekPreview(it, gesture.targetOffset) }
        isLastJumpForward?.let { JumpFlash(it, video.stepSeconds) }
        gesture.volume?.let { VolumePreview(it, Modifier.align(Alignment.CenterEnd)) }
    }
}

private const val JUMP_SHOWN_MS = 600L
