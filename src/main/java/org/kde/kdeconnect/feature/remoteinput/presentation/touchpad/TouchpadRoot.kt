/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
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
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components.KeyCaptureField
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components.MouseButtons
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components.TouchpadSurface
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures.rememberTouchpadGestures
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.keyboard.rememberRemoteKeyboard
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TouchpadRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    onComposeText: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: TouchpadViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                TouchpadEvent.Close -> currentOnClose()
            }
        }
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(TouchpadAction.ScreenResumed)
        onPauseOrDispose { viewModel.onAction(TouchpadAction.ScreenPaused) }
    }

    val keyboard = rememberRemoteKeyboard(
        showsAtFirst = state.touchpad?.settings?.showsKeyboard,
        isSupported = state.touchpad?.isKeyboardSupported == true,
    )
    TouchpadChrome(
        touchpad = state.touchpad,
        onToggleKeyboard = keyboard::toggle,
        onComposeText = { keyboard.ifSupported(onComposeText) },
        onOpenSettings = onOpenSettings,
        onClick = { viewModel.onAction(TouchpadAction.Send(RemoteInput.Click(it))) },
    )

    TouchpadScreen(
        state = state,
        onAction = viewModel::onAction,
        keyboardFocusRequester = keyboard.focusRequester,
        paddingValues = paddingValues,
    )
}

@Composable
private fun TouchpadChrome(
    touchpad: Touchpad?,
    onToggleKeyboard: () -> Unit,
    onComposeText: () -> Unit,
    onOpenSettings: () -> Unit,
    onClick: (MouseButton) -> Unit,
) {
    val deviceName = touchpad?.device?.name
    val showsMouseButtons = touchpad?.settings?.showsMouseButtons != false
    val keyboardLabel = stringResource(R.string.show_keyboard)
    val composeLabel = stringResource(R.string.open_compose_send)
    val settingsLabel = stringResource(R.string.device_menu_plugins)
    val rightClickLabel = stringResource(R.string.right_click)
    val middleClickLabel = stringResource(R.string.middle_click)
    val currentOnToggleKeyboard by rememberUpdatedState(onToggleKeyboard)
    val currentOnComposeText by rememberUpdatedState(onComposeText)
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)
    val currentOnClick by rememberUpdatedState(onClick)
    ScreenChromeEffect(
        remember(
            deviceName, showsMouseButtons, keyboardLabel, composeLabel, settingsLabel, rightClickLabel, middleClickLabel,
        ) {
            ScreenChrome(
                subtitle = deviceName,
                actions = buildList {
                    add(ScreenAction(keyboardLabel, AppIcons.Keyboard) { currentOnToggleKeyboard() })
                    add(ScreenAction(composeLabel, AppIcons.EditNote) { currentOnComposeText() })
                    add(ScreenAction(settingsLabel, AppIcons.Settings) { currentOnOpenSettings() })
                    if (!showsMouseButtons) {
                        add(ScreenAction(rightClickLabel) { currentOnClick(MouseButton.Right) })
                        add(ScreenAction(middleClickLabel) { currentOnClick(MouseButton.Middle) })
                    }
                },
            )
        }
    )
}

@Composable
fun TouchpadScreen(
    state: TouchpadState,
    onAction: (TouchpadAction) -> Unit,
    keyboardFocusRequester: FocusRequester,
    paddingValues: PaddingValues,
) {
    val touchpad = state.touchpad ?: return
    val gestures = rememberTouchpadGestures(settings = touchpad.settings, onAction = onAction)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .consumeWindowInsets(paddingValues)
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            TouchpadSurface(
                gestures = gestures,
                dragsWithDoubleTap = touchpad.settings.dragsWithDoubleTap,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            if (touchpad.settings.showsMouseButtons) MouseButtons(onClick = gestures::click)
        }
        KeyCaptureField(
            onInput = { onAction(TouchpadAction.Send(it)) },
            focusRequester = keyboardFocusRequester,
            modifier = Modifier
                .align(Alignment.Center)
                .size(1.dp),
        )
        DeviceDisconnectedOverlay(isReachable = touchpad.device.isReachable)
    }
}

@KdePortraitThemePreviews
@Composable
private fun TouchpadPreview() {
    KdeTheme {
        TouchpadScreen(
            state = TouchpadState(
                Touchpad(
                    device = DeviceStatus("Studio Laptop", isReachable = true),
                    isKeyboardSupported = true,
                    settings = TouchpadSettings(),
                )
            ),
            onAction = {},
            keyboardFocusRequester = remember { FocusRequester() },
            paddingValues = PaddingValues(),
        )
    }
}
