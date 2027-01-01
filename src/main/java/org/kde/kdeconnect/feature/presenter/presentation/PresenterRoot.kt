/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.ui.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.core.ui.window.KeepScreenOnEffect
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.presentation.components.NextSlideButton
import org.kde.kdeconnect.feature.presenter.presentation.components.PointerButton
import org.kde.kdeconnect.feature.presenter.presentation.components.PresentationTimer
import org.kde.kdeconnect.feature.presenter.presentation.components.PreviousSlideButton
import org.kde.kdeconnect.feature.presenter.presentation.components.ZoomControls
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PresenterRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    viewModel: PresenterViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                PresenterEvent.Close -> currentOnClose()
            }
        }
    }

    PresenterChrome(presentation = state.presentation, onAction = viewModel::onAction)
    KeepScreenOnEffect()
    if (state.presentation?.usesVolumeKeys == true) {
        SlideVolumeKeysEffect(
            onNext = { viewModel.onAction(PresenterAction.Press(PresenterKey.NextSlide)) },
            onPrevious = { viewModel.onAction(PresenterAction.Press(PresenterKey.PreviousSlide)) },
        )
    }

    PresenterScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@Composable
private fun PresenterChrome(presentation: Presentation?, onAction: (PresenterAction) -> Unit) {
    val volumeKeysHint = stringResource(R.string.presenter_volume_keys_subtitle)
    val fullscreenLabel = stringResource(R.string.presenter_fullscreen)
    val exitLabel = stringResource(R.string.presenter_exit)
    val timerLabel = stringResource(R.string.presenter_show_timer)
    val zoomLabel = stringResource(R.string.presenter_change_zoom)
    val subtitle = if (presentation?.usesVolumeKeys == true) volumeKeysHint else presentation?.device?.name
    val currentOnAction by rememberUpdatedState(onAction)
    ScreenChromeEffect(
        remember(subtitle, fullscreenLabel, exitLabel, timerLabel, zoomLabel) {
            ScreenChrome(
                subtitle = subtitle,
                actions = listOf(
                    ScreenAction(fullscreenLabel) { currentOnAction(PresenterAction.Press(PresenterKey.Fullscreen)) },
                    ScreenAction(exitLabel) { currentOnAction(PresenterAction.Press(PresenterKey.Exit)) },
                    ScreenAction(timerLabel) { currentOnAction(PresenterAction.ShowTimer) },
                    ScreenAction(zoomLabel) { currentOnAction(PresenterAction.ShowZoom) },
                ),
            )
        }
    )
}

@Composable
fun PresenterScreen(
    state: PresenterState,
    onAction: (PresenterAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val presentation = state.presentation ?: return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(SpacingTokens.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            state.timer?.let { PresentationTimer(timer = it, onAction = onAction) }
            if (state.isZoomVisible) ZoomControls(onAction = onAction)
            NextSlideButton(onClick = { onAction(PresenterAction.Press(PresenterKey.NextSlide)) })
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
            ) {
                PreviousSlideButton(
                    onClick = { onAction(PresenterAction.Press(PresenterKey.PreviousSlide)) },
                    modifier = Modifier.weight(1f),
                )
                if (state.canPoint) {
                    PointerButton(
                        onHold = { onAction(PresenterAction.StartPointing) },
                        onRelease = { onAction(PresenterAction.StopPointing) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        DeviceDisconnectedOverlay(isReachable = presentation.device.isReachable)
    }
}

@KdePortraitThemePreviews
@Composable
private fun PresenterPreview() {
    KdeTheme {
        PresenterScreen(
            state = PresenterState(
                presentation = Presentation(
                    device = DeviceStatus("Studio Laptop", isReachable = true),
                    usesVolumeKeys = true,
                    pointerSensitivity = 50,
                ),
                canPoint = true,
                timer = TimerState(isRunning = true, elapsedSeconds = 754),
                isZoomVisible = true,
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
