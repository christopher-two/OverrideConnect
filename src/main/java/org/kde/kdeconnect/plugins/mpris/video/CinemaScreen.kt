/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import org.kde.kdeconnect.plugins.mpris.player.TransportGroup
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

private const val CONTROLS_MILLIS = 3500L

/**
 * A black screen that stays on while watching: the picture and dim controls that hide on their
 * own. It expects a black color scheme.
 */
@Composable
internal fun CinemaScreen(
    ui: VideoUi,
    actions: VideoActions,
    position: () -> Long,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    pictureModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    // Controls that vanish can't be found by exploring the screen with a finger
    val alwaysShow = remember(context) {
        (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager).isTouchExplorationEnabled
    }
    var touches by remember { mutableIntStateOf(0) }
    var awake by remember { mutableStateOf(true) }
    LaunchedEffect(touches, ui.playing) {
        awake = true
        // A paused video keeps them at hand
        if (ui.playing && !alwaysShow) {
            delay(CONTROLS_MILLIS)
            awake = false
        }
    }
    val wake: () -> Unit = { touches++ }
    val waking = remember(actions) {
        actions.copy(
            onStep = { wake(); actions.onStep(it) },
            onSeekTo = { wake(); actions.onSeekTo(it) },
            onPlayPause = { wake(); actions.onPlayPause() },
        )
    }

    BackHandler(onBack = onExit)
    KeepWatching()

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) { detectTapGestures { wake() } }
            .safeDrawingPadding(),
    ) {
        val height = maxHeight
        val pictureAlpha by animateFloatAsState(if (awake) 0.85f else 0.65f, tween(600), label = "dim")
        Column(
            Modifier
                .align(Alignment.Center)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier
                    .widthIn(max = (height * 0.45f) * 16 / 9)
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .graphicsLayer { alpha = pictureAlpha },
            ) {
                VideoStage(ui, waking, position, corner = 24, modifier = pictureModifier.fillMaxSize(), onTap = wake)
            }
            Heading(ui, size = 18, centered = true, color = colors.onSurfaceVariant)

            // The room is kept while they are away, so that nothing jumps
            Box(Modifier.fillMaxWidth().height(160.dp)) {
                androidx.compose.animation.AnimatedVisibility(awake, enter = fadeIn(), exit = fadeOut(tween(600))) {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(Modifier.graphicsLayer { alpha = 0.6f }) {
                            Seek(ui, waking, position, waves = false)
                        }
                        CinemaTransport(ui, waking)
                    }
                }
            }
        }

        AnimatedVisibility(
            awake,
            enter = fadeIn(),
            exit = fadeOut(tween(600)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        ) {
            FilledIconButton(
                onClick = onExit,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = colors.surfaceContainer,
                    contentColor = colors.onSurfaceVariant,
                ),
                modifier = Modifier.size(48.dp),
            ) {
                Icon(AppIcons.Close, stringResource(R.string.mpris_cinema_exit))
            }
        }

        Text(
            stringResource(if (awake) R.string.mpris_cinema_screen_on else R.string.mpris_cinema_tap),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        )
    }
}

@Composable
private fun CinemaTransport(ui: VideoUi, actions: VideoActions) {
    val colors = MaterialTheme.colorScheme
    // The same group as elsewhere, in the quietest colors of the scheme
    MaterialTheme(
        colorScheme = colors.copy(
            primary = colors.surfaceContainerHighest,
            onPrimary = colors.onSurfaceVariant,
            secondaryContainer = colors.surfaceContainer,
            onSecondaryContainer = colors.onSurfaceVariant,
        )
    ) {
        TransportGroup(
            playing = ui.playing,
            showSkips = ui.seekable,
            previousEnabled = ui.seekable,
            playEnabled = ui.playEnabled,
            nextEnabled = ui.seekable,
            onPrevious = { actions.onStep(false) },
            onPlayPause = actions.onPlayPause,
            onNext = { actions.onStep(true) },
            modifier = Modifier
                .widthIn(max = 320.dp)
                .height(72.dp),
            previousLabel = stringResource(R.string.mpris_step_back, ui.stepSeconds),
            nextLabel = stringResource(R.string.mpris_step_forward, ui.stepSeconds),
            roundSides = true,
            previousIcon = { StepGlyph(ui.stepSeconds, forward = false, colors.onSurfaceVariant) },
            nextIcon = { StepGlyph(ui.stepSeconds, forward = true, colors.onSurfaceVariant) },
        )
    }
}

/** Keeps the screen on and the system bars away for as long as this is composed. */
@Composable
private fun KeepWatching() {
    val view = LocalView.current
    val window = LocalActivity.current?.window
    DisposableEffect(view, window) {
        val wasOn = view.keepScreenOn
        view.keepScreenOn = true
        val bars = window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            view.keepScreenOn = wasOn
            bars?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
