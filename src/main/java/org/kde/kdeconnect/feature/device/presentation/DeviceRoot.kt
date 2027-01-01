/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.device.DeviceType
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.device.PluginKeys
import org.kde.kdeconnect.core.ui.accessibility.announceForAccessibility
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.device.domain.model.Battery
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.NowPlaying
import org.kde.kdeconnect.feature.device.domain.model.PluginTool
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin
import org.kde.kdeconnect.feature.device.presentation.components.ConnectedDeviceContent
import org.kde.kdeconnect.feature.device.presentation.components.DeviceMenuSheet
import org.kde.kdeconnect.feature.device.presentation.components.DevicePairingContent
import org.kde.kdeconnect.feature.device.presentation.components.DeviceToolbar
import org.kde.kdeconnect.feature.device.presentation.components.EncryptionSheet
import org.kde.kdeconnect.feature.device.presentation.components.UnreachableDeviceContent
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DeviceRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    onOpenPlayer: (playerName: String) -> Unit,
    onOpenPluginList: () -> Unit,
    onRunTool: (toolId: String) -> Unit,
    permissionDialog: @Composable (plugin: RestrictedPlugin, onFinished: () -> Unit) -> Unit,
    viewModel: DeviceViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val currentOnClose by rememberUpdatedState(onClose)
    var isMenuVisible by remember { mutableStateOf(false) }
    var explainedPlugin by remember { mutableStateOf<RestrictedPlugin?>(null) }

    LifecycleStartEffect(viewModel) {
        viewModel.onAction(DeviceAction.ScreenStarted)
        onStopOrDispose { viewModel.onAction(DeviceAction.ScreenStopped) }
    }
    LaunchedEffect(viewModel, context, resources) {
        viewModel.events.collect { event ->
            when (event) {
                DeviceEvent.Close -> currentOnClose()
                DeviceEvent.PairingSucceeded ->
                    context.announceForAccessibility(resources.getString(R.string.pair_succeeded))
            }
        }
    }

    val name = state.device?.name
    val hasMenu = state.hasMenu
    val menuLabel = stringResource(R.string.overflow_menu)
    ScreenChromeEffect(
        remember(name, hasMenu, menuLabel) {
            ScreenChrome(
                title = name,
                actions = if (hasMenu) {
                    listOf(ScreenAction(menuLabel, AppIcons.MoreVert) { isMenuVisible = true })
                } else {
                    emptyList()
                },
            )
        }
    )

    DeviceScreen(
        state = state,
        onAction = viewModel::onAction,
        onClose = onClose,
        onOpenPlayer = onOpenPlayer,
        onOpenPluginList = onOpenPluginList,
        onRunTool = onRunTool,
        onExplainPermission = { explainedPlugin = it },
        paddingValues = paddingValues,
    )

    if (isMenuVisible) {
        DeviceMenuSheet(
            state = state,
            onAction = viewModel::onAction,
            onOpenPluginList = onOpenPluginList,
            onRunTool = onRunTool,
            onDismiss = { isMenuVisible = false },
        )
    }
    state.encryptionInfo?.let { encryptionInfo ->
        EncryptionSheet(
            deviceName = name.orEmpty(),
            encryptionInfo = encryptionInfo,
            onDismiss = { viewModel.onAction(DeviceAction.HideEncryption) },
        )
    }
    explainedPlugin?.let { plugin ->
        permissionDialog(plugin) { explainedPlugin = null }
    }
}

@Composable
fun DeviceScreen(
    state: DeviceState,
    onAction: (DeviceAction) -> Unit,
    onClose: () -> Unit,
    onOpenPlayer: (playerName: String) -> Unit,
    onOpenPluginList: () -> Unit,
    onRunTool: (toolId: String) -> Unit,
    onExplainPermission: (RestrictedPlugin) -> Unit,
    paddingValues: PaddingValues,
) {
    val device = state.device ?: return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        when {
            state.isConnected -> {
                ConnectedDeviceContent(
                    device = device,
                    tools = state.tools,
                    onOpenPlayer = { onOpenPlayer(device.nowPlaying?.playerName.orEmpty()) },
                    onTogglePlayback = { onAction(DeviceAction.TogglePlayback) },
                    onRunTool = onRunTool,
                    onExplainPermission = onExplainPermission,
                )
                DeviceToolbar(
                    quickActions = device.quickActions,
                    onRunTool = onRunTool,
                    onOpenPluginList = onOpenPluginList,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            !device.isReachable -> UnreachableDeviceContent(
                message = if (device.isPaired) {
                    stringResource(R.string.device_make_sure_awake, device.name)
                } else {
                    stringResource(R.string.unreachable_unpaired_description)
                },
                isRefreshing = state.isRefreshing,
                onRefresh = { onAction(DeviceAction.Refresh) },
                onShowAllDevices = onClose,
            )
            else -> DevicePairingContent(
                device = device,
                error = state.pairingError,
                onRequestPairing = { onAction(DeviceAction.RequestPairing) },
                onAcceptPairing = { onAction(DeviceAction.AcceptPairing) },
                onRejectPairing = { onAction(DeviceAction.RejectPairing) },
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun DevicePreview() {
    KdeTheme {
        DeviceScreen(
            state = DeviceState(
                device = DeviceDetails(
                    id = "1",
                    name = "Studio Laptop",
                    type = DeviceType.LAPTOP,
                    isReachable = true,
                    pairState = PairState.Paired,
                    battery = Battery(percent = 78, isCharging = true),
                    nowPlaying = NowPlaying(
                        playerName = "spotify",
                        title = "Song",
                        artist = "Artist",
                        isPlaying = true,
                        canPlayPause = true,
                    ),
                    tools = listOf(
                        PluginTool("1", PluginKeys.MOUSEPAD, "Remote input"),
                        PluginTool("2", PluginKeys.SHARE, "Send files"),
                        PluginTool("3", PluginKeys.RUN_COMMAND, "Run command"),
                    ),
                    quickActions = listOf(PluginTool("4", PluginKeys.PING, "Send ping")),
                    restrictedPlugins = listOf(
                        RestrictedPlugin(PluginKeys.CONTACTS, "Contacts", isOptional = false),
                    ),
                ),
            ),
            onAction = {},
            onClose = {},
            onOpenPlayer = {},
            onOpenPluginList = {},
            onRunTool = {},
            onExplainPermission = {},
            paddingValues = PaddingValues(),
        )
    }
}
