/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pairing

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.helpers.TrustedNetworkHelper
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.ui.CustomDevicesActivity
import org.kde.kdeconnect.ui.TrustedNetworksActivity
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.KdeFabMenuItem
import org.kde.kdeconnect.ui.compose.components.KdeFabMenuState
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

private const val PAIRING_PREFS_NAME = "permission_prefs"

private fun hasRequestedPermission(context: Context, permission: String): Boolean =
    context.getSharedPreferences(PAIRING_PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(permission, false)

private fun markPermissionRequested(context: Context, permission: String) {
    context.getSharedPreferences(PAIRING_PREFS_NAME, Context.MODE_PRIVATE)
        .edit { putBoolean(permission, true) }
}

private fun updatePermissionsState(context: Context, viewModel: PairingViewModel) {
    val hasNotificationsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    val hasLocalNetworkPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_LOCAL_NETWORK
        ) == PackageManager.PERMISSION_GRANTED
    viewModel.updatePermissions(
        hasNotificationsPermission = hasNotificationsPermission,
        hasLocalNetworkPermission = hasLocalNetworkPermission,
    )
}

private fun updateDevicesState(viewModel: PairingViewModel) {
    val allDevices = KdeConnect.getInstance().devices.values.filter {
        it.isReachable || it.isPaired
    }
    viewModel.updateDevices(devices = allDevices)
}

private fun updateConnectivityState(context: Context, viewModel: PairingViewModel, connected: Boolean) {
    viewModel.updateConnectivity(
        isWifiAvailable = connected,
        isTrustedNetwork = TrustedNetworkHelper.isTrustedNetwork(context),
    )
}

@Composable
fun PairingRoute(
    onDeviceClick: (Device) -> Unit,
    fabMenuState: KdeFabMenuState,
    permissionsVersion: Int = 0,
    viewModel: PairingViewModel = viewModel(),
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.pairingUiState.collectAsStateWithLifecycle()
    val deviceName = DeviceHelper.getDeviceName(context)

    // Battery level and plugin availability change without the device list changing: refresh on plugin updates.
    val pluginsChangedListener = remember(viewModel) {
        Device.PluginsChangedListener { _ -> updateDevicesState(viewModel) }
    }
    val connectedIds = uiState.connected.map { it.id }
    DisposableEffect(pluginsChangedListener, connectedIds) {
        val devices = KdeConnect.getInstance().devices.values.filter { it.isReachable && it.isPaired }
        devices.forEach { it.addPluginsChangedListener(pluginsChangedListener) }
        onDispose {
            devices.forEach { it.removePluginsChangedListener(pluginsChangedListener) }
        }
    }

    // Launchers must live in the composition; use latest context reference inside callbacks.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            updatePermissionsState(context, viewModel)
            KdeConnect.getInstance().reloadAllDevicePlugins()
        }
    }
    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            updatePermissionsState(context, viewModel)
            BackgroundService.ForceRefreshConnections(context)
        }
    }
    val appSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        updatePermissionsState(context, viewModel)
    }
    val trustedNetworksLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        BackgroundService.ForceRefreshConnections(context)
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val mainHandler = Handler(Looper.getMainLooper())
        val deviceListCallback = KdeConnect.DeviceListChangedCallback {
            mainHandler.post {
                updateDevicesState(viewModel)
                BackgroundService.instance?.isConnectedToNonCellularNetwork?.value?.let { connected ->
                    updateConnectivityState(context, viewModel, connected)
                }
            }
        }
        KdeConnect.getInstance().addDeviceListChangedCallback("PairingRoute", deviceListCallback)

        val connectivityObserver = Observer<Boolean> { connected ->
            updateConnectivityState(context, viewModel, connected)
        }
        var observedService: BackgroundService? = null

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    BackgroundService.ForceRefreshConnections(context)
                    updatePermissionsState(context, viewModel)
                    updateDevicesState(viewModel)
                    val service = BackgroundService.instance
                    if (service != null) {
                        observedService = service
                        service.isConnectedToNonCellularNetwork.observe(lifecycleOwner, connectivityObserver)
                    } else {
                        updateConnectivityState(context, viewModel, true)
                    }
                }

                Lifecycle.Event.ON_RESUME -> {
                    updatePermissionsState(context, viewModel)
                    updateDevicesState(viewModel)
                }

                Lifecycle.Event.ON_STOP -> {
                    observedService?.isConnectedToNonCellularNetwork?.removeObserver(connectivityObserver)
                    observedService = null
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        // Run the initial start logic in case the lifecycle is already started.
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            BackgroundService.ForceRefreshConnections(context)
            updatePermissionsState(context, viewModel)
            updateDevicesState(viewModel)
            BackgroundService.instance?.let { service ->
                observedService = service
                service.isConnectedToNonCellularNetwork.observe(lifecycleOwner, connectivityObserver)
            } ?: updateConnectivityState(context, viewModel, true)
        } else {
            updatePermissionsState(context, viewModel)
            updateConnectivityState(context, viewModel, BackgroundService.instance?.isConnectedToNonCellularNetwork?.value ?: true)
        }

        onDispose {
            KdeConnect.getInstance().removeDeviceListChangedCallback("PairingRoute")
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            observedService?.isConnectedToNonCellularNetwork?.removeObserver(connectivityObserver)
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    LaunchedEffect(permissionsVersion) {
        updatePermissionsState(context, viewModel)
        updateDevicesState(viewModel)
    }

    val openAppDetailsSettings = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        appSettingsLauncher.launch(intent)
    }

    val refreshLabel = stringResource(R.string.refresh)
    val customDeviceListLabel = stringResource(R.string.pairing_add_by_ip)
    val trustedNetworksLabel = stringResource(R.string.trusted_networks)
    val fabMenuItems = remember(viewModel, context, trustedNetworksLauncher, refreshLabel, customDeviceListLabel, trustedNetworksLabel) {
        listOf(
            KdeFabMenuItem(
                label = refreshLabel,
                icon = AppIcons.Refresh,
                onClick = { viewModel.onRefresh() },
            ),
            KdeFabMenuItem(
                label = customDeviceListLabel,
                icon = AppIcons.AddCircleOutline,
                onClick = {
                    context.startActivity(Intent(context, CustomDevicesActivity::class.java))
                },
            ),
            KdeFabMenuItem(
                label = trustedNetworksLabel,
                icon = AppIcons.Wifi,
                onClick = {
                    trustedNetworksLauncher.launch(
                        Intent(context, TrustedNetworksActivity::class.java)
                    )
                },
            ),
        )
    }
    // The FAB menu is drawn by the app overlay next to the navigation toolbar; hand it our items.
    DisposableEffect(fabMenuState, fabMenuItems) {
        fabMenuState.items = fabMenuItems
        onDispose { fabMenuState.items = emptyList() }
    }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.devices),
                subTitle = stringResource(R.string.pairing_visible_as, deviceName),
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PairingScreen(
                uiState = uiState,
                onClick = { deviceId ->
                    viewModel.getDeviceById(deviceId)?.let(onDeviceClick)
                },
                onWifiSettingsClick = {
                    context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                },
                onNotificationSettingsClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasRequestedBefore = hasRequestedPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                        val shouldShowRationale = activity != null &&
                            ActivityCompat.shouldShowRequestPermissionRationale(
                                activity,
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        if (hasRequestedBefore && !shouldShowRationale) {
                            openAppDetailsSettings()
                        } else {
                            markPermissionRequested(context, Manifest.permission.POST_NOTIFICATIONS)
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        openAppDetailsSettings()
                    }
                },
                onLocalNetworkPermissionClick = @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN) {
                    val hasRequestedBefore = hasRequestedPermission(
                        context,
                        Manifest.permission.ACCESS_LOCAL_NETWORK
                    )
                    val shouldShowRationale = activity != null &&
                        ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.ACCESS_LOCAL_NETWORK
                        )
                    if (hasRequestedBefore && !shouldShowRationale) {
                        openAppDetailsSettings()
                    } else {
                        markPermissionRequested(context, Manifest.permission.ACCESS_LOCAL_NETWORK)
                        localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
                    }
                },
                onRefresh = { viewModel.onRefresh() },
                onSendFilesClick = { deviceId ->
                    // Same action as the Share plugin's button on the device screen.
                    val device = viewModel.getDeviceById(deviceId)
                    val button = device?.getPlugin<SharePlugin>()?.getUiButtons()?.firstOrNull()
                    if (activity != null && button != null) button.onClick(activity)
                },
                onMediaClick = { deviceId ->
                    // Same action as the MPRIS plugin's button on the device screen.
                    val device = viewModel.getDeviceById(deviceId)
                    val button = device?.getPlugin<MprisPlugin>()?.getUiButtons()?.firstOrNull()
                    if (activity != null && button != null) button.onClick(activity)
                },
                onAddDeviceByIpClick = {
                    context.startActivity(Intent(context, CustomDevicesActivity::class.java))
                },
            )
        }
    }
}
