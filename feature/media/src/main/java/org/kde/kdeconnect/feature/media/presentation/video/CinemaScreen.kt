/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video

import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import kotlinx.coroutines.delay
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.window.HideSystemBarsEffect
import org.kde.kdeconnect.core.ui.window.KeepScreenOnEffect
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.MediaTitle
import org.kde.kdeconnect.feature.media.domain.model.PlaybackPosition
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.rememberPlaybackClock
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoHeading
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoSeekBar
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoStage
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoTransport

/**
 * The video in the dark: everything is black but its picture, and the controls go away by themselves until the
 * screen is touched.
 */
@Composable
internal fun CinemaScreen(
    video: VideoUi,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
    pictureModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val onExit = { onAction(PlayerAction.SetCinema(false)) }
    val position = rememberPlaybackClock(video.position)
    var touches by remember { mutableIntStateOf(0) }
    val isAwake = rememberIsAwake(isPlaying = video.isPlaying, touches = touches)
    val onWakingAction: (PlayerAction) -> Unit = {
        touches++
        onAction(it)
    }

    BackHandler(onBack = onExit)
    KeepScreenOnEffect()
    HideSystemBarsEffect()

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) { detectTapGestures { touches++ } }
            .safeDrawingPadding(),
    ) {
        val height = maxHeight
        val pictureAlpha by animateFloatAsState(if (isAwake) 0.85f else 0.65f, tween(FADE_MS), label = "dim")
        Column(
            Modifier
                .align(Alignment.Center)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.md),
        ) {
            VideoStage(
                video = video,
                position = position,
                onAction = onWakingAction,
                corner = 24.dp,
                onTap = { touches++ },
                modifier = Modifier
                    .widthIn(max = (height * 0.45f) * 16 / 9)
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .graphicsLayer { alpha = pictureAlpha }
                    .then(pictureModifier),
            )
            VideoHeading(
                video = video,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
            )
            CinemaControls(
                video = video,
                position = position,
                isVisible = isAwake,
                onAction = onWakingAction,
                // The room is kept while they are away, so that nothing jumps
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
            )
        }
        ExitButton(
            isVisible = isAwake,
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(SpacingTokens.md),
        )
        Text(
            text = stringResource(if (isAwake) R.string.mpris_cinema_screen_on else R.string.mpris_cinema_tap),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = SpacingTokens.lg),
        )
    }
}

/** True for a while after each touch, and always while it's paused. */
@Composable
private fun rememberIsAwake(isPlaying: Boolean, touches: Int): Boolean {
    val context = LocalContext.current
    // Controls that vanish can't be found by exploring the screen with a finger
    val isExploredByTouch = remember(context) {
        context.getSystemService<AccessibilityManager>()?.isTouchExplorationEnabled == true
    }
    var isAwake by remember { mutableStateOf(true) }
    LaunchedEffect(touches, isPlaying) {
        isAwake = true
        if (isPlaying && !isExploredByTouch) {
            delay(AWAKE_MS)
            isAwake = false
        }
    }
    return isAwake
}

@Composable
private fun CinemaControls(
    video: VideoUi,
    position: () -> Long,
    isVisible: Boolean,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier) {
        AnimatedVisibility(isVisible, enter = fadeIn(), exit = fadeOut(tween(FADE_MS))) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.md),
            ) {
                Box(Modifier.graphicsLayer { alpha = 0.6f }) {
                    VideoSeekBar(video, position, onAction, hasWaves = false)
                }
                // The same group as elsewhere, in the quietest colors of the scheme
                MaterialTheme(
                    colorScheme = colors.copy(
                        primary = colors.surfaceContainerHighest,
                        onPrimary = colors.onSurfaceVariant,
                        secondaryContainer = colors.surfaceContainer,
                        onSecondaryContainer = colors.onSurfaceVariant,
                    )
                ) {
                    VideoTransport(
                        video = video,
                        onAction = onAction,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .height(72.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExitButton(isVisible: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(isVisible, enter = fadeIn(), exit = fadeOut(tween(FADE_MS)), modifier = modifier) {
        FilledIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.size(48.dp),
        ) {
            Icon(AppIcons.Close, stringResource(R.string.mpris_cinema_exit))
        }
    }
}

private const val AWAKE_MS = 3_500L
private const val FADE_MS = 600

@Preview(device = Devices.AUTOMOTIVE_1024p)
@Composable
private fun CinemaPreview() {
    KdeTheme {
        CinemaScreen(
            video = VideoUi(
                title = MediaTitle("A Film", year = "2024"),
                source = "vlc",
                picture = null,
                position = PlaybackPosition(reportedMs = 1_200_000, reportedAtMs = 0),
                lengthMs = 7_200_000,
                stepSeconds = 10,
                canSeek = true,
                canPlayPause = true,
                canGoPrevious = false,
                canGoNext = false,
                volume = 60,
                hasOutputs = true,
                canContinueHere = false,
                canType = true,
                hasSubtitles = true,
                isFullscreen = false,
            ),
            onAction = {},
        )
    }
}
