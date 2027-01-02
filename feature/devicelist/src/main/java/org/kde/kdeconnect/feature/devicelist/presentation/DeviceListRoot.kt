/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.components.KdeFabMenuItem
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.SectionHeader
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.core.ui.window.safeDrawingBottomPadding
import org.kde.kdeconnect.feature.devicelist.R
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary
import org.kde.kdeconnect.feature.devicelist.presentation.components.ConnectedDeviceCard
import org.kde.kdeconnect.feature.devicelist.presentation.components.DeviceListWarningRow
import org.kde.kdeconnect.feature.devicelist.presentation.components.LookingForDevicesRow
import org.kde.kdeconnect.feature.devicelist.presentation.components.NearbyDeviceRow
import org.kde.kdeconnect.feature.devicelist.presentation.components.NoDevicesPlaceholder
import org.kde.kdeconnect.feature.devicelist.presentation.components.RememberedDeviceRow
import org.kde.kdeconnect.feature.navigation.R as NavigationR

@Composable
fun DeviceListRoot(
    paddingValues: PaddingValues,
    onOpenDevice: (deviceId: String) -> Unit,
    onOpenCustomDevices: () -> Unit,
    onOpenTrustedNetworks: () -> Unit,
    onSendFiles: (deviceId: String) -> Unit,
    onControlMedia: (deviceId: String) -> Unit,
    viewModel: DeviceListViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current

    var requestedPermission by rememberSaveable { mutableStateOf<AppPermission?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        requestedPermission?.takeIf { isGranted }
            ?.let { viewModel.onAction(DeviceListAction.PermissionGranted(it)) }
    }

    LifecycleStartEffect(viewModel) {
        viewModel.onAction(DeviceListAction.ScreenStarted)
        onStopOrDispose { }
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(DeviceListAction.ScreenResumed)
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel, permissionLauncher, context) {
        viewModel.events.collect { event ->
            when (event) {
                is DeviceListEvent.RequestPermission -> {
                    requestedPermission = event.permission
                    permissionLauncher.launch(event.permission.androidName)
                }
                DeviceListEvent.OpenAppSettings -> context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    )
                )
            }
        }
    }

    DeviceListChrome(
        thisDeviceName = state.thisDeviceName,
        onRefresh = { viewModel.onAction(DeviceListAction.Refresh) },
        onOpenCustomDevices = onOpenCustomDevices,
        onOpenTrustedNetworks = onOpenTrustedNetworks,
    )

    DeviceListScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenDevice = onOpenDevice,
        onSendFiles = onSendFiles,
        onControlMedia = onControlMedia,
        onAddDeviceByIp = onOpenCustomDevices,
        onPermissionClick = { permission ->
            val canExplain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission.androidName)
            viewModel.onAction(DeviceListAction.RequestPermission(permission, canExplain))
        },
        onOpenNetworkSettings = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) },
        paddingValues = paddingValues,
    )
}

/** The name of this device goes under the title, and what isn't about any device, in the menu of the button. */
@Composable
private fun DeviceListChrome(
    thisDeviceName: String,
    onRefresh: () -> Unit,
    onOpenCustomDevices: () -> Unit,
    onOpenTrustedNetworks: () -> Unit,
) {
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val currentOnOpenCustomDevices by rememberUpdatedState(onOpenCustomDevices)
    val currentOnOpenTrustedNetworks by rememberUpdatedState(onOpenTrustedNetworks)
    val subtitle = if (thisDeviceName.isEmpty()) null else stringResource(R.string.pairing_visible_as, thisDeviceName)
    val refreshLabel = stringResource(UiR.string.refresh)
    val customDevicesLabel = stringResource(R.string.pairing_add_by_ip)
    val trustedNetworksLabel = stringResource(NavigationR.string.trusted_networks)
    ScreenChromeEffect(
        remember(subtitle, refreshLabel, customDevicesLabel, trustedNetworksLabel) {
            ScreenChrome(
                subtitle = subtitle,
                fabMenuItems = listOf(
                    KdeFabMenuItem(refreshLabel, AppIcons.Refresh, onClick = { currentOnRefresh() }),
                    KdeFabMenuItem(customDevicesLabel, AppIcons.AddCircleOutline, onClick = { currentOnOpenCustomDevices() }),
                    KdeFabMenuItem(trustedNetworksLabel, AppIcons.Wifi, onClick = { currentOnOpenTrustedNetworks() }),
                ),
            )
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DeviceListScreen(
    state: DeviceListState,
    onAction: (DeviceListAction) -> Unit,
    onOpenDevice: (deviceId: String) -> Unit,
    onSendFiles: (deviceId: String) -> Unit,
    onControlMedia: (deviceId: String) -> Unit,
    onAddDeviceByIp: () -> Unit,
    onPermissionClick: (AppPermission) -> Unit,
    onOpenNetworkSettings: () -> Unit,
    paddingValues: PaddingValues,
) {
    val pullRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onAction(DeviceListAction.Refresh) },
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        state = pullRefreshState,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = pullRefreshState,
                isRefreshing = state.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Extra bottom space so the last item can scroll above the floating navigation toolbar
            contentPadding = PaddingValues(bottom = safeDrawingBottomPadding().calculateBottomPadding() + 120.dp),
        ) {
            items(state.warnings, key = { it }) { warning ->
                DeviceListWarningRow(
                    warning = warning,
                    onClick = when (warning) {
                        DeviceListWarning.NoLocalNetworkPermission -> {
                            { onPermissionClick(AppPermission.LocalNetwork) }
                        }
                        DeviceListWarning.NoNotificationsPermission -> {
                            { onPermissionClick(AppPermission.Notifications) }
                        }
                        DeviceListWarning.NoNetwork -> onOpenNetworkSettings
                        DeviceListWarning.DuplicateNames, DeviceListWarning.UntrustedNetwork -> null
                    },
                )
            }
            // Until the devices are read there is no telling whether there are any
            when {
                state.isLoading -> Unit
                state.isEmpty -> item { NoDevicesPlaceholder(onAddDeviceByIp = onAddDeviceByIp) }
                else -> devices(
                    devices = state.devices,
                    onOpenDevice = onOpenDevice,
                    onSendFiles = onSendFiles,
                    onControlMedia = onControlMedia,
                )
            }
        }
    }
}

private fun LazyListScope.devices(
    devices: DeviceList,
    onOpenDevice: (deviceId: String) -> Unit,
    onSendFiles: (deviceId: String) -> Unit,
    onControlMedia: (deviceId: String) -> Unit,
) {
    items(devices.connected, key = { it.id }) { device ->
        ConnectedDeviceCard(
            device = device,
            onOpen = { onOpenDevice(device.id) },
            onSendFiles = { onSendFiles(device.id) },
            onControlMedia = { onControlMedia(device.id) },
        )
    }
    if (devices.nearby.isNotEmpty()) {
        item { PreferenceCategory(title = stringResource(R.string.pairing_nearby)) }
        item {
            KdeGroup(modifier = Modifier.padding(vertical = SpacingTokens.xs)) {
                devices.nearby.forEach { device ->
                    NearbyDeviceRow(device = device, onClick = { onOpenDevice(device.id) })
                }
            }
        }
    }
    if (devices.remembered.isNotEmpty()) {
        item { SectionHeader(title = stringResource(R.string.category_remembered_devices)) }
        item {
            KdeGroup(modifier = Modifier.padding(vertical = SpacingTokens.xs)) {
                devices.remembered.forEach { device ->
                    RememberedDeviceRow(device = device, onClick = { onOpenDevice(device.id) })
                }
            }
        }
    }
    item { LookingForDevicesRow() }
}

@KdeThemePreviews
@Composable
private fun DeviceListPreview() {
    KdeTheme {
        DeviceListScreen(
            state = DeviceListState(
                isLoading = false,
                warnings = listOf(DeviceListWarning.DuplicateNames),
                devices = DeviceList(
                    connected = listOf(
                        DeviceSummary(
                            id = "1",
                            name = "Studio Laptop",
                            type = DeviceType.LAPTOP,
                            isReachable = true,
                            isPaired = true,
                            batteryPercent = 78,
                            canReceiveFiles = true,
                            canControlMedia = true,
                        ),
                    ),
                    nearby = listOf(
                        DeviceSummary("2", "Device 1", DeviceType.LAPTOP, isReachable = true, isPaired = false),
                        DeviceSummary(
                            id = "3",
                            name = "Device 2",
                            type = DeviceType.DESKTOP,
                            isReachable = true,
                            isPaired = false,
                            hasNewerProtocol = true,
                        ),
                    ),
                    remembered = listOf(
                        DeviceSummary("4", "Tablet", DeviceType.TABLET, isReachable = false, isPaired = true),
                    ),
                ),
            ),
            onAction = {},
            onOpenDevice = {},
            onSendFiles = {},
            onControlMedia = {},
            onAddDeviceByIp = {},
            onPermissionClick = {},
            onOpenNetworkSettings = {},
            paddingValues = PaddingValues(),
        )
    }
}

@KdeThemePreviews
@Composable
private fun DeviceListEmptyPreview() {
    KdeTheme {
        DeviceListScreen(
            state = DeviceListState(isLoading = false, warnings = listOf(DeviceListWarning.NoNetwork)),
            onAction = {},
            onOpenDevice = {},
            onSendFiles = {},
            onControlMedia = {},
            onAddDeviceByIp = {},
            onPermissionClick = {},
            onOpenNetworkSettings = {},
            paddingValues = PaddingValues(),
        )
    }
}
