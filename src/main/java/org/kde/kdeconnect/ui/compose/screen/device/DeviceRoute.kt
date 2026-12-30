/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.device

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityReportPlugin
import org.kde.kdeconnect.ui.PluginSettingsActivity
import org.kde.kdeconnect.ui.compose.KdeDropdownMenuItem
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.PluginDialogHost
import org.kde.kdeconnect_tp.R

private data class PermissionDialogTarget(
    val plugin: Plugin,
    val optional: Boolean,
)

@Composable
fun DeviceRoute(
    deviceId: String,
    onOpenDrawer: () -> Unit,
    onNavigateToOverview: () -> Unit,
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

    var showEncryptionDialog by remember { mutableStateOf(false) }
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

    // Read refreshState to make sure recomposition captures the latest device state.
    val refreshKey = refreshState.intValue
    LaunchedEffect(device, refreshKey) {
        device.hidePairingNotification()
    }

    val pairStatus = device.pairStatus
    val subtitle = remember(refreshKey, isReachable, device.isPaired, deviceName) {
        if (!(device.isPaired && isReachable)) {
            null
        } else {
            val batteryPlugin = device.getPlugin<BatteryPlugin>()
            val connectivityPlugin = device.getPlugin<ConnectivityReportPlugin>()

            val batteryInfo = batteryPlugin?.remoteBatteryInfo
            val batteryStatus = if (batteryInfo != null) {
                val resId = when {
                    batteryInfo.isCharging -> R.string.battery_status_charging_format
                    BatteryPlugin.isLowBattery(batteryInfo) -> R.string.battery_status_low_format
                    else -> R.string.battery_status_format
                }
                context.getString(resId, batteryInfo.currentCharge)
            } else {
                null
            }

            val connectivityInfoMap = connectivityPlugin?.remoteConnectivityInfo
            val connectivityStatus = if (!connectivityInfoMap.isNullOrEmpty()) {
                connectivityInfoMap.values
                    .map { it.networkType }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .joinToString(", ")
                    .ifEmpty { null }
            } else {
                null
            }

            when {
                batteryStatus != null && connectivityStatus != null -> "$batteryStatus  •  $connectivityStatus"
                batteryStatus != null -> batteryStatus
                connectivityStatus != null -> connectivityStatus
                else -> null
            }
        }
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

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = deviceName,
                subTitle = subtitle,
                navIcon = Icons.Default.Menu,
                navIconDescription = stringResource(R.string.open),
                navIconOnClick = onOpenDrawer,
                actions = {
                    val menuEntries: Collection<Plugin.PluginUiMenuEntry> = if (isReachable) {
                        device.loadedPlugins.values.flatMap { plugin -> plugin.getUiMenuEntries() }
                    } else {
                        emptyList()
                    }
                    KdeOverflowMenu { dismiss ->
                        menuEntries.forEach { entry ->
                            KdeDropdownMenuItem(
                                text = entry.name,
                                onClick = {
                                    dismiss()
                                    activity?.let { entry.onClick(it) }
                                }
                            )
                        }
                        if (device.isPaired || isReachable) {
                            KdeDropdownMenuItem(
                                text = stringResource(R.string.device_menu_plugins),
                                onClick = {
                                    dismiss()
                                    context.startActivity(
                                        PluginSettingsActivity.createIntent(context, deviceId)
                                    )
                                }
                            )
                        }
                        if (isReachable) {
                            KdeDropdownMenuItem(
                                text = stringResource(R.string.encryption_info_title),
                                onClick = {
                                    dismiss()
                                    showEncryptionDialog = true
                                }
                            )
                        }
                        if (device.isPaired) {
                            KdeDropdownMenuItem(
                                text = stringResource(R.string.device_menu_unpair),
                                onClick = {
                                    dismiss()
                                    device.unpair()
                                    onNavigateToOverview()
                                }
                            )
                        }
                        if (pairStatus == PairingHandler.PairState.Requested) {
                            KdeDropdownMenuItem(
                                text = stringResource(R.string.cancel_pairing),
                                onClick = {
                                    dismiss()
                                    device.cancelPairing()
                                    requestRefresh()
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (pairStatus) {
                PairingHandler.PairState.Paired -> {
                    if (isReachable) {
                        val pluginsWithButtons = device.loadedPlugins.values.flatMap { plugin ->
                            plugin.getUiButtons()
                        }
                        val pluginsNeedPermissions = device.pluginsWithoutPermissions.values.filter { plugin ->
                            device.isPluginEnabled(plugin.pluginKey)
                        }
                        val pluginsNeedOptionalPermissions = device.pluginsWithoutOptionalPermissions.values.filter { plugin ->
                            device.isPluginEnabled(plugin.pluginKey)
                        }
                        PluginsScreen(
                            pluginsWithButtons = pluginsWithButtons,
                            pluginsNeedPermissions = pluginsNeedPermissions,
                            pluginsNeedOptionalPermissions = pluginsNeedOptionalPermissions,
                            onButtonClick = { button ->
                                activity?.let { button.onClick(it) }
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
                            message = stringResource(id = R.string.unreachable_description),
                            isRefreshing = isRefreshing,
                            onRefresh = refreshDevicesAction,
                        )
                    }
                }

                else -> {
                    if (!isReachable) {
                        DeviceErrorScreen(
                            message = stringResource(id = R.string.unreachable_unpaired_description),
                            isRefreshing = isRefreshing,
                            onRefresh = refreshDevicesAction,
                        )
                    } else {
                        DevicePairingScreen(
                            pairStatus = pairStatus,
                            verificationKey = device.verificationKey ?: "",
                            pairMessage = pairingErrorMessage,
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
        }
    }

    if (showEncryptionDialog) {
        val myFingerprint = remember(showEncryptionDialog) {
            SslHelper.getCertificateHash(SslHelper.certificate)
        }
        val remoteFingerprint = remember(showEncryptionDialog, device) {
            SslHelper.getCertificateHash(device.certificate)
        }
        AlertDialog(
            onDismissRequest = { showEncryptionDialog = false },
            title = { Text(stringResource(R.string.encryption_info_title)) },
            text = {
                Text(
                    "${stringResource(R.string.my_device_fingerprint)}\n$myFingerprint\n\n" +
                        "${stringResource(R.string.remote_device_fingerprint)}\n$remoteFingerprint\n\n" +
                        "${stringResource(R.string.protocol_version)} ${device.protocolVersion}"
                )
            },
            confirmButton = {
                TextButton(onClick = { showEncryptionDialog = false }) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }

    if (dialogSpec != null && permissionDialogTarget != null) {
        PluginDialogHost(
            dialog = dialogSpec,
            deviceId = device.deviceId,
            pluginKey = permissionDialogTarget!!.plugin.pluginKey,
            onFinished = { permissionDialogTarget = null },
        )
    }
}
