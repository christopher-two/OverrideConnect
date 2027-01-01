/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteKey
import org.kde.kdeconnect.feature.remoteinput.domain.model.TvRemote
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.components.MicrophonePermissionDialog
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.components.RemoteButton
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.speech.rememberSpeechInput
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BigscreenRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    onOpenTouchpad: () -> Unit,
    viewModel: BigscreenViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnOpenTouchpad by rememberUpdatedState(onOpenTouchpad)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                BigscreenEvent.Close -> currentOnClose()
            }
        }
    }
    val speechInput = rememberSpeechInput(onText = { viewModel.onAction(BigscreenAction.TypeText(it)) })
    val deviceName = state.remote?.device?.name
    val touchpadLabel = stringResource(R.string.show_mouse_and_keyboard)
    ScreenChromeEffect(
        remember(deviceName, touchpadLabel) {
            ScreenChrome(
                subtitle = deviceName,
                actions = listOf(ScreenAction(touchpadLabel, AppIcons.TouchApp) { currentOnOpenTouchpad() }),
            )
        }
    )

    BigscreenScreen(
        state = state,
        onAction = viewModel::onAction,
        onSpeak = speechInput::start.takeIf { speechInput.isAvailable },
        paddingValues = paddingValues,
    )

    if (speechInput.isPermissionExplained) {
        MicrophonePermissionDialog(
            onConfirm = speechInput::askPermission,
            onDismiss = speechInput::dismissExplanation,
        )
    }
}

/** @param onSpeak null if the phone can't understand what is said */
@Composable
fun BigscreenScreen(
    state: BigscreenState,
    onAction: (BigscreenAction) -> Unit,
    onSpeak: (() -> Unit)?,
    paddingValues: PaddingValues,
) {
    val remote = state.remote ?: return
    val onPress: (RemoteKey) -> Unit = { onAction(BigscreenAction.Press(it)) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(SpacingTokens.xs),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        ) {
            RemoteButtonRow {
                RemoteButton(AppIcons.Home, R.string.bigscreen_home, { onPress(RemoteKey.Home) }, remote.showsHome)
                RemoteButton(AppIcons.ArrowDropUp, R.string.bigscreen_up, { onPress(RemoteKey.Up) })
                RemoteButton(AppIcons.Close, R.string.bigscreen_close, { onPress(RemoteKey.Close) }, remote.showsClose)
            }
            RemoteButtonRow {
                RemoteButton(AppIcons.ArrowBack, R.string.bigscreen_left, { onPress(RemoteKey.Left) })
                RemoteButton(AppIcons.KeyboardReturn, R.string.bigscreen_select, { onPress(RemoteKey.Select) })
                RemoteButton(AppIcons.ArrowForward, R.string.bigscreen_right, { onPress(RemoteKey.Right) })
            }
            RemoteButtonRow {
                RemoteButton(AppIcons.ArrowBack, R.string.bigscreen_back, { onPress(RemoteKey.Back) }, remote.showsBack)
                RemoteButton(AppIcons.ArrowDropDown, R.string.bigscreen_down, { onPress(RemoteKey.Down) })
                RemoteButton(AppIcons.Mic, R.string.bigscreen_mic, { onSpeak?.invoke() }, onSpeak != null)
            }
        }
        DeviceDisconnectedOverlay(isReachable = remote.device.isReachable)
    }
}

@Composable
private fun ColumnScope.RemoteButtonRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        content = content,
    )
}

@KdePortraitThemePreviews
@Composable
private fun BigscreenPreview() {
    KdeTheme {
        BigscreenScreen(
            state = BigscreenState(
                TvRemote(
                    device = DeviceStatus("Living room", isReachable = true),
                    showsHome = true,
                    showsBack = true,
                    showsClose = false,
                )
            ),
            onAction = {},
            onSpeak = {},
            paddingValues = PaddingValues(),
        )
    }
}
