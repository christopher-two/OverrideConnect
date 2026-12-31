/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.device

import android.app.Activity
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.PairingHandler
import org.kde.kdeconnect.helpers.security.SslHelper
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.battery.BatteryPlugin
import org.kde.kdeconnect.plugins.clipboard.ClipboardPlugin
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityReportPlugin
import org.kde.kdeconnect.plugins.findremotedevice.FindRemoteDevicePlugin
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.mpris.player.CoverSeeds
import org.kde.kdeconnect.plugins.notifications.NotificationsPlugin
import org.kde.kdeconnect.plugins.ping.PingPlugin
import org.kde.kdeconnect.plugins.presenter.PresenterPlugin
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.PluginDialogHost
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect_tp.R

private data class PermissionDialogTarget(
    val plugin: Plugin,
    val optional: Boolean,
)

/** One action of the device: a bottom toolbar icon and a row of the device menu. */
private data class DeviceAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val summary: String? = null,
)

private const val DEVICE_MPRIS_HANDLER_ID = "device_route"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceRoute(
    deviceId: String,
    onNavigateToOverview: () -> Unit,
    onOpenPlayer: (playerName: String) -> Unit,
    viewModel: DeviceViewModel = viewModel(),
) {
    val device = remember(deviceId) { KdeConnect.getInstance().getDevice(deviceId) }
    if (device == null) {
        LaunchedEffect(deviceId) {
            onNavigateToOverview()
        }
        return
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val coroutineScope = rememberCoroutineScope()
    val refreshState = remember { mutableIntStateOf(0) }
    val requestRefresh: () -> Unit = {
        mainHandler.post { refreshState.intValue++ }
    }

    val deviceName by device.nameFlow.collectAsStateWithLifecycle()
    val isReachable by device.isReachableFlow.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pairingErrorMessage by viewModel.pairingErrorMessage.collectAsStateWithLifecycle()

    var showMenuSheet by remember { mutableStateOf(false) }
    var showEncryptionSheet by remember { mutableStateOf(false) }
    var permissionDialogTarget by remember { mutableStateOf<PermissionDialogTarget?>(null) }

    val pairingCallback = remember(device, context) {
        object : PairingHandler.PairingCallback {
            override fun incomingPairRequest() {
                requestRefresh()
            }

            override fun pairingSuccessful() {
                val accessibilityManager = context.getSystemService<AccessibilityManager>()
                if (accessibilityManager?.isEnabled == true) {
                    @Suppress("DEPRECATION")
                    val event = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        AccessibilityEvent(AccessibilityEvent.TYPE_ANNOUNCEMENT)
                    } else {
                        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT)
                    }
                    event.text.add(context.getString(R.string.pair_succeeded))
                    accessibilityManager.sendAccessibilityEvent(event)
                }
                requestRefresh()
            }

            override fun pairingFailed(error: String) {
                mainHandler.post {
                    viewModel.setPairingErrorMessage(error)
                    refreshState.intValue++
                }
            }

            override fun unpaired(device: Device) {
                mainHandler.post {
                    viewModel.setPairingErrorMessage(null)
                    refreshState.intValue++
                }
            }
        }
    }

    val pluginsChangedListener = remember(device) {
        Device.PluginsChangedListener { requestRefresh() }
    }

    DisposableEffect(device) {
        device.addPairingCallback(pairingCallback)
        device.addPluginsChangedListener(pluginsChangedListener)
        onDispose {
            device.removePairingCallback(pairingCallback)
            device.removePluginsChangedListener(pluginsChangedListener)
            viewModel.setRefreshing(false)
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    // The now-playing card follows the MPRIS player: refresh on every status or list change.
    val mprisPlugin = device.getPlugin<MprisPlugin>()
    DisposableEffect(mprisPlugin) {
        mprisPlugin?.setPlayerStatusUpdatedHandler(DEVICE_MPRIS_HANDLER_ID, requestRefresh)
        mprisPlugin?.setPlayerListUpdatedHandler(DEVICE_MPRIS_HANDLER_ID, requestRefresh)
        onDispose {
            mprisPlugin?.removePlayerStatusUpdatedHandler(DEVICE_MPRIS_HANDLER_ID)
            mprisPlugin?.removePlayerListUpdatedHandler(DEVICE_MPRIS_HANDLER_ID)
        }
    }

    // Read refreshState to make sure recomposition captures the latest device state.
    val refreshKey = refreshState.intValue
    LaunchedEffect(device, refreshKey) {
        device.hidePairingNotification()
    }

    val pairStatus = device.pairStatus
    val isPairedAndReachable = device.isPaired && isReachable

    // Status chips under the top bar (replace the old battery/network subtitle).
    val batteryInfo = remember(refreshKey, isPairedAndReachable) {
        if (isPairedAndReachable) device.getPlugin<BatteryPlugin>()?.remoteBatteryInfo else null
    }
    val networkTypes = remember(refreshKey, isPairedAndReachable) {
        if (isPairedAndReachable) {
            device.getPlugin<ConnectivityReportPlugin>()?.remoteConnectivityInfo?.values
                ?.map { it.networkType }
                ?.filter { it.isNotEmpty() }
                ?.distinct()
                ?.joinToString(", ")
                ?.ifEmpty { null }
        } else {
            null
        }
    }
    val connectedLabel = networkTypes?.let { "${stringResource(R.string.pairing_connected)} · $it" }
        ?: stringResource(R.string.pairing_connected)

    // Now-playing: the playing player, or the first one, when it has a title.
    val nowPlaying = remember(refreshKey, mprisPlugin) {
        mprisPlugin
            ?.let { plugin -> plugin.playingPlayer ?: plugin.getPlayerStatus(plugin.playerList.firstOrNull()) }
            ?.takeIf { it.title.isNotEmpty() }
    }
    // Cover of that song. It is fetched in the background: the status handler refreshes when it arrives.
    val nowPlayingArt = remember(refreshKey, nowPlaying) {
        runCatching { nowPlaying?.getAlbumArt() }.getOrNull()
    }
    // Find the cover's color now, so that the player has it from the first frame when it opens
    val nowPlayingArtUrl = nowPlaying?.albumArtUrl.orEmpty()
    LaunchedEffect(nowPlayingArt, nowPlayingArtUrl) {
        if (nowPlayingArt != null) CoverSeeds.find(nowPlayingArtUrl, nowPlayingArt)
    }

    val refreshDevicesAction: () -> Unit = {
        BackgroundService.ForceRefreshConnections(context)
        viewModel.setRefreshing(true)
        coroutineScope.launch {
            delay(1500)
            viewModel.setRefreshing(false)
        }
    }

    val dialogSpec = remember(permissionDialogTarget) {
        permissionDialogTarget?.let { target ->
            if (target.optional) {
                target.plugin.optionalPermissionExplanationDialog
            } else {
                target.plugin.permissionExplanationDialog
            }
        }
    }

    // Plugin menu entries (Ring, Send clipboard, Send ping...) and plugin settings.
    val showActions = pairStatus == PairingHandler.PairState.Paired && isReachable
    val pluginEntries = if (isReachable) {
        device.loadedPlugins.values.flatMap { plugin ->
            plugin.getUiMenuEntries().map { entry ->
                DeviceAction(
                    label = entry.name,
                    icon = pluginEntryIcon(plugin),
                    onClick = { activity?.let { entry.onClick(it) } },
                    summary = if (plugin is FindRemoteDevicePlugin) stringResource(R.string.device_ring_summary) else null,
                )
            }
        }
    } else {
        emptyList()
    }
    val settingsAction = if (device.isPaired || isReachable) {
        DeviceAction(
            label = stringResource(R.string.device_menu_plugins),
            icon = AppIcons.Settings,
            onClick = {
                context.startActivity(
                    PluginSettingsActivity.createIntent(context, deviceId)
                )
            },
        )
    } else {
        null
    }
    val toolbarActions = if (showActions) pluginEntries + listOfNotNull(settingsAction) else emptyList()
    val hasMenu = device.isPaired || isReachable || pairStatus == PairingHandler.PairState.Requested

    Scaffold(
        topBar = {
            // Single-row top bar: back, device name and the actions button.
            KdeTopAppBar(
                title = deviceName,
                navIconDescription = stringResource(R.string.navigate_up),
                navIconOnClick = onNavigateToOverview,
                actions = {
                    if (hasMenu) {
                        FilledIconButton(
                            onClick = { showMenuSheet = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceBright,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Icon(AppIcons.MoreVert, stringResource(R.string.overflow_menu))
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (pairStatus) {
                PairingHandler.PairState.Paired -> {
                    if (isReachable) {
                        val pluginsNeedPermissions = device.pluginsWithoutPermissions.values.filter { plugin ->
                            device.isPluginEnabled(plugin.pluginKey)
                        }
                        val pluginsNeedOptionalPermissions = device.pluginsWithoutOptionalPermissions.values.filter { plugin ->
                            device.isPluginEnabled(plugin.pluginKey)
                        }
                        // Tiles in mockup order; the Multimedia tile only when there is no now-playing card.
                        val tiles = device.loadedPlugins.values
                            .flatMap { plugin -> plugin.getUiButtons().map { button -> plugin to button } }
                            .filterNot { (plugin, _) -> nowPlaying != null && plugin is MprisPlugin }
                            .sortedBy { (plugin, _) -> tileOrder(plugin) }
                        val tileButtons = tiles.map { (_, button) -> button }
                        // The player opens inside this activity, so it can grow out of what was tapped
                        val playerTile = tiles.firstOrNull { (plugin, _) -> plugin is MprisPlugin }?.second
                        PluginsScreen(
                            connectedLabel = connectedLabel,
                            batteryPercent = batteryInfo?.currentCharge,
                            isCharging = batteryInfo?.isCharging == true,
                            nowPlaying = nowPlaying,
                            nowPlayingArt = nowPlayingArt,
                            onNowPlayingClick = { onOpenPlayer(nowPlaying?.playerName.orEmpty()) },
                            playerTransitionId = deviceId,
                            onNowPlayingPlayPause = { nowPlaying?.sendPlayPause() },
                            pluginsWithButtons = tileButtons,
                            pluginsNeedPermissions = pluginsNeedPermissions,
                            pluginsNeedOptionalPermissions = pluginsNeedOptionalPermissions,
                            onButtonClick = { button ->
                                if (button === playerTile) {
                                    onOpenPlayer("")
                                } else {
                                    activity?.let { button.onClick(it) }
                                }
                            },
                            actionNeedPermissions = { plugin ->
                                permissionDialogTarget = PermissionDialogTarget(plugin, optional = false)
                            },
                            actionNeedOptionalPermissions = { plugin ->
                                permissionDialogTarget = PermissionDialogTarget(plugin, optional = true)
                            },
                        )
                    } else {
                        DeviceErrorScreen(
                            message = stringResource(id = R.string.device_make_sure_awake, deviceName),
                            isRefreshing = isRefreshing,
                            onRefresh = refreshDevicesAction,
                            onNavigateToOverview = onNavigateToOverview,
                        )
                    }
                }

                else -> {
                    if (!isReachable) {
                        DeviceErrorScreen(
                            message = stringResource(id = R.string.unreachable_unpaired_description),
                            isRefreshing = isRefreshing,
                            onRefresh = refreshDevicesAction,
                            onNavigateToOverview = onNavigateToOverview,
                        )
                    } else {
                        DevicePairingScreen(
                            pairStatus = pairStatus,
                            verificationKey = device.verificationKey ?: "",
                            pairMessage = pairingErrorMessage,
                            deviceName = deviceName,
                            deviceType = device.deviceType,
                            onRequestPairing = {
                                viewModel.setPairingErrorMessage(null)
                                device.requestPairing()
                                requestRefresh()
                            },
                            onAcceptPairing = {
                                device.acceptPairing()
                                requestRefresh()
                            },
                            onRejectPairing = {
                                device.cancelPairing()
                                onNavigateToOverview()
                            }
                        )
                    }
                }
            }

            // Icon-only toolbar floating over the content (no bottom bar strip).
            if (showActions && toolbarActions.isNotEmpty()) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                        toolbarContainerColor = MaterialTheme.colorScheme.surfaceBright,
                    ),
                ) {
                    toolbarActions.forEach { action ->
                        IconButton(
                            onClick = action.onClick,
                            modifier = Modifier.size(52.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showActions && pluginEntries.isNotEmpty()) {
                    KdeGroup {
                        pluginEntries.forEach { action ->
                            PreferenceRow(
                                title = action.label,
                                summary = action.summary,
                                icon = action.icon,
                                // No trailing chevron: these rows run an action directly.
                                trailing = {},
                                onClick = {
                                    showMenuSheet = false
                                    action.onClick()
                                },
                            )
                        }
                    }
                }

                if (settingsAction != null || isReachable || pairStatus == PairingHandler.PairState.Requested) {
                    KdeGroup {
                        settingsAction?.let { action ->
                            PreferenceRow(
                                title = action.label,
                                icon = action.icon,
                                onClick = {
                                    showMenuSheet = false
                                    action.onClick()
                                },
                            )
                        }
                        if (isReachable) {
                            PreferenceRow(
                                title = stringResource(R.string.encryption_info_title),
                                icon = AppIcons.Key,
                                onClick = {
                                    showMenuSheet = false
                                    showEncryptionSheet = true
                                },
                            )
                        }
                        if (pairStatus == PairingHandler.PairState.Requested) {
                            PreferenceRow(
                                title = stringResource(R.string.cancel_pairing),
                                icon = AppIcons.Close,
                                trailing = {},
                                onClick = {
                                    showMenuSheet = false
                                    device.cancelPairing()
                                    requestRefresh()
                                },
                            )
                        }
                    }
                }

                if (device.isPaired) {
                    Button(
                        onClick = {
                            showMenuSheet = false
                            device.unpair()
                            onNavigateToOverview()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(ButtonDefaults.LargeContainerHeight),
                        contentPadding = ButtonDefaults.LargeContentPadding,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                    ) {
                        Icon(
                            imageVector = AppIcons.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.LargeIconSize),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.device_menu_unpair),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }

    if (showEncryptionSheet) {
        val myFingerprint = remember(showEncryptionSheet) {
            SslHelper.getCertificateHash(SslHelper.certificate)
        }
        val remoteFingerprint = remember(showEncryptionSheet, device) {
            SslHelper.getCertificateHash(device.certificate)
        }
        ModalBottomSheet(
            onDismissRequest = { showEncryptionSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.device_encryption),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                FingerprintCard(
                    label = stringResource(R.string.device_encryption_this_device),
                    fingerprint = myFingerprint,
                )
                FingerprintCard(
                    label = stringResource(R.string.device_encryption_remote_device, deviceName),
                    fingerprint = remoteFingerprint,
                )
                Text(
                    text = "${stringResource(R.string.protocol_version)} ${device.protocolVersion}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                FilledTonalButton(
                    onClick = { showEncryptionSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.LargeContainerHeight),
                    contentPadding = ButtonDefaults.LargeContentPadding,
                ) {
                    Text(
                        text = stringResource(R.string.device_done),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }

    if (dialogSpec != null && permissionDialogTarget != null) {
        val target = permissionDialogTarget!!
        PluginDialogHost(
            dialog = dialogSpec,
            deviceId = device.deviceId,
            pluginKey = target.plugin.pluginKey,
            icon = if (target.plugin is NotificationsPlugin) AppIcons.NotificationsActive else AppIcons.Lock,
            onFinished = { permissionDialogTarget = null },
        )
    }
}

/** Fingerprint in a surfaceBright card: monospace, eight bytes per line. */
@Composable
private fun FingerprintCard(label: String, fingerprint: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceBright)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = formatFingerprint(fingerprint),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 22.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Splits "aa:bb:..." into lines of eight bytes each. */
private fun formatFingerprint(fingerprint: String): String =
    fingerprint.split(':')
        .filter { it.isNotEmpty() }
        .chunked(8)
        .joinToString("\n") { line -> line.joinToString(":") }

/** Order of the plugin tiles: Remote input, Send files, Run command, Presentation, Multimedia, others. */
private fun tileOrder(plugin: Plugin): Int = when (plugin) {
    is MousePadPlugin -> 0
    is SharePlugin -> 1
    is RunCommandPlugin -> 2
    is PresenterPlugin -> 3
    is MprisPlugin -> 4
    else -> 5
}

private fun pluginEntryIcon(plugin: Plugin): ImageVector = when (plugin) {
    is FindRemoteDevicePlugin -> AppIcons.NotificationsActive
    is ClipboardPlugin -> AppIcons.ContentPaste
    is PingPlugin -> AppIcons.WifiTethering
    else -> AppIcons.PlayArrow
}
