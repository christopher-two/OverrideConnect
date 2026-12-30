/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.launch
import org.kde.kdeconnect.ui.AboutDestination
import org.kde.kdeconnect.ui.DeviceDestination
import org.kde.kdeconnect.ui.MainDestination
import org.kde.kdeconnect.ui.MainDeviceItem
import org.kde.kdeconnect.ui.MainUiState
import org.kde.kdeconnect.ui.MainViewModel
import org.kde.kdeconnect.ui.OverviewDestination
import org.kde.kdeconnect.ui.SettingsDestination
import org.kde.kdeconnect.ui.compose.screen.about.AboutRoute
import org.kde.kdeconnect.ui.compose.screen.device.DeviceRoute
import org.kde.kdeconnect.ui.compose.screen.pairing.PairingRoute
import org.kde.kdeconnect.ui.compose.screen.settings.SettingsRoute
import org.kde.kdeconnect.ui.navigateAbout
import org.kde.kdeconnect.ui.navigateDevice
import org.kde.kdeconnect.ui.navigateOverview
import org.kde.kdeconnect.ui.navigateSettings
import org.kde.kdeconnect_tp.R

private const val SCREEN_TRANSITION_DURATION_MS = 300

/**
 * Screens enter from the bottom moving up and leave from their current position moving down.
 */
private fun verticalScreenTransition(): ContentTransform = ContentTransform(
    targetContentEnter = slideInVertically(
        animationSpec = tween(SCREEN_TRANSITION_DURATION_MS),
        initialOffsetY = { fullHeight -> fullHeight },
    ),
    initialContentExit = slideOutVertically(
        animationSpec = tween(SCREEN_TRANSITION_DURATION_MS),
        targetOffsetY = { fullHeight -> fullHeight },
    ),
)

@Composable
fun KdeConnectApp(
    viewModel: MainViewModel,
    initialDestination: MainDestination,
    permissionsVersion: Int,
    onBackStackAvailable: (NavBackStack<NavKey>?) -> Unit,
) {
    val backStack = rememberNavBackStack(initialDestination)
    DisposableEffect(backStack) {
        onBackStackAvailable(backStack)
        onDispose { onBackStackAvailable(null) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentDestination = backStack.lastOrNull() as? MainDestination
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val isWideLayout = LocalConfiguration.current.screenWidthDp >= 820

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onStart()
    }

    val openDrawer: () -> Unit = {
        if (!isWideLayout) {
            coroutineScope.launch { drawerState.open() }
        }
    }
    val navigateOverview: () -> Unit = {
        viewModel.saveSelectedDevice(null)
        coroutineScope.launch { drawerState.close() }
        backStack.navigateOverview()
    }
    val navigateDevice: (String) -> Unit = { deviceId ->
        viewModel.saveSelectedDevice(deviceId)
        coroutineScope.launch { drawerState.close() }
        backStack.navigateDevice(deviceId)
    }
    val navigateSettings: () -> Unit = {
        coroutineScope.launch { drawerState.close() }
        backStack.navigateSettings()
    }
    val navigateAbout: () -> Unit = {
        coroutineScope.launch { drawerState.close() }
        backStack.navigateAbout()
    }

    val drawerContent: @Composable () -> Unit = {
        MainDrawerContent(
            uiState = uiState,
            currentDestination = currentDestination,
            onOverviewClick = navigateOverview,
            onDeviceClick = navigateDevice,
            onSettingsClick = navigateSettings,
            onAboutClick = navigateAbout,
        )
    }

    val appContent: @Composable () -> Unit = {
        val entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        )
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            entryDecorators = entryDecorators,
            transitionSpec = { verticalScreenTransition() },
            popTransitionSpec = { verticalScreenTransition() },
            predictivePopTransitionSpec = { _ -> verticalScreenTransition() },
            entryProvider = entryProvider<NavKey> {
                entry<OverviewDestination> {
                    PairingRoute(
                        onDeviceClick = { device -> navigateDevice(device.deviceId) },
                        onOpenDrawer = openDrawer,
                        permissionsVersion = permissionsVersion,
                    )
                }
                entry<DeviceDestination> { destination ->
                    DeviceRoute(
                        deviceId = destination.deviceId,
                        onOpenDrawer = openDrawer,
                        onNavigateToOverview = navigateOverview,
                    )
                }
                entry<SettingsDestination> {
                    SettingsRoute(onOpenDrawer = openDrawer)
                }
                entry<AboutDestination> {
                    AboutRoute(onOpenDrawer = openDrawer)
                }
            },
        )
    }

    if (isWideLayout) {
        Row(modifier = Modifier.fillMaxSize()) {
            Surface(
                tonalElevation = 1.dp,
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight(),
            ) {
                drawerContent()
            }
            Box(modifier = Modifier.weight(1f)) {
                appContent()
            }
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    drawerContent()
                }
            },
            content = {
                appContent()
            },
        )
    }
}

@Composable
private fun MainDrawerContent(
    uiState: MainUiState,
    currentDestination: MainDestination?,
    onOverviewClick: () -> Unit,
    onDeviceClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (uiState.localDeviceIconRes != 0) {
                Icon(
                    painter = painterResource(uiState.localDeviceIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.kde_connect),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = uiState.localDeviceName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider()
        Text(
            text = stringResource(R.string.devices),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 28.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        )
        uiState.devices.forEach { device: MainDeviceItem ->
            NavigationDrawerItem(
                label = {
                    Text(
                        text = device.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                selected = currentDestination is DeviceDestination &&
                    currentDestination.deviceId == device.id,
                onClick = { onDeviceClick(device.id) },
                icon = {
                    Icon(
                        painter = painterResource(device.iconRes),
                        contentDescription = null,
                    )
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
            )
        }
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.pair_new_device)) },
            selected = currentDestination is OverviewDestination,
            onClick = onOverviewClick,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_action_content_add_circle_outline_32dp),
                    contentDescription = null,
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.settings)) },
            selected = currentDestination is SettingsDestination,
            onClick = onSettingsClick,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_24dp),
                    contentDescription = null,
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.about)) },
            selected = currentDestination is AboutDestination,
            onClick = onAboutClick,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_baseline_info_24),
                    contentDescription = null,
                )
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )
    }
}
