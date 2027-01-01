/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.ui.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.core.ui.window.HideSystemBarsEffect
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawButtonCorner
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.components.DrawButton
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.components.DrawingPad
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DigitizerRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: DigitizerViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                DigitizerEvent.Close -> currentOnClose()
            }
        }
    }
    LifecycleStartEffect(viewModel) {
        viewModel.onAction(DigitizerAction.ScreenStarted)
        onStopOrDispose { viewModel.onAction(DigitizerAction.ScreenStopped) }
    }
    BackHandler(enabled = state.isFullscreen) { viewModel.onAction(DigitizerAction.ExitFullscreen) }
    if (state.isFullscreen) HideSystemBarsEffect()

    val deviceName = state.tablet?.device?.name
    val fullscreenLabel = stringResource(R.string.enable_fullscreen)
    val settingsLabel = stringResource(R.string.device_menu_plugins)
    ScreenChromeEffect(
        remember(deviceName, state.isFullscreen, fullscreenLabel, settingsLabel, viewModel) {
            ScreenChrome(
                subtitle = deviceName,
                actions = listOf(
                    ScreenAction(fullscreenLabel, AppIcons.OpenInFull) {
                        viewModel.onAction(DigitizerAction.EnterFullscreen)
                    },
                    ScreenAction(settingsLabel, AppIcons.Settings) { currentOnOpenSettings() },
                ),
                isFullscreen = state.isFullscreen,
            )
        }
    )

    DigitizerScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@Composable
fun DigitizerScreen(
    state: DigitizerState,
    onAction: (DigitizerAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val tablet = state.tablet ?: return
    // A finger only draws while the other hand holds the button
    var isFingerDown by remember { mutableStateOf(false) }
    var isFingerDrawing by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (state.isFullscreen) PaddingValues() else paddingValues),
    ) {
        DrawingPad(
            isFingerDrawing = isFingerDrawing,
            onPenEvent = { onAction(DigitizerAction.Draw(it)) },
            onFingerDownChange = { isFingerDown = it },
            onTouchEnded = { isFingerDrawing = false },
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { onAction(DigitizerAction.PadResized(it.width, it.height)) },
        )
        tablet.drawButtonCorner?.let { corner ->
            DrawButton(
                isEnabled = isFingerDown,
                onHoldChange = { isFingerDrawing = it },
                modifier = Modifier
                    .align(corner.alignment)
                    .padding(SpacingTokens.md),
            )
        }
        DeviceDisconnectedOverlay(isReachable = tablet.device.isReachable)
    }
}

private val DrawButtonCorner.alignment: Alignment
    get() = when (this) {
        DrawButtonCorner.TopStart -> Alignment.TopStart
        DrawButtonCorner.TopEnd -> Alignment.TopEnd
        DrawButtonCorner.BottomStart -> Alignment.BottomStart
        DrawButtonCorner.BottomEnd -> Alignment.BottomEnd
    }

@KdePortraitThemePreviews
@Composable
private fun DigitizerPreview() {
    KdeTheme {
        DigitizerScreen(
            state = DigitizerState(
                DrawingTablet(
                    device = DeviceStatus("Studio Laptop", isReachable = true),
                    drawButtonCorner = DrawButtonCorner.BottomStart,
                )
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
