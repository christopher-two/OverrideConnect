/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.kde.kdeconnect.ui.AboutDestination
import org.kde.kdeconnect.ui.DeviceDestination
import org.kde.kdeconnect.ui.MainDestination
import org.kde.kdeconnect.ui.MainViewModel
import org.kde.kdeconnect.ui.OverviewDestination
import org.kde.kdeconnect.ui.PlayerDestination
import org.kde.kdeconnect.ui.SettingsDestination
import org.kde.kdeconnect.ui.compose.components.KdeFabMenu
import org.kde.kdeconnect.ui.compose.components.KdeFabMenuScrim
import org.kde.kdeconnect.ui.compose.components.KdeFabMenuState
import org.kde.kdeconnect.ui.compose.screen.about.AboutRoute
import org.kde.kdeconnect.ui.compose.screen.device.DeviceRoute
import org.kde.kdeconnect.ui.compose.screen.device.PlayerRoute
import org.kde.kdeconnect.ui.compose.screen.pairing.PairingRoute
import org.kde.kdeconnect.ui.compose.screen.settings.SettingsRoute
import org.kde.kdeconnect.ui.navigateAbout
import org.kde.kdeconnect.ui.navigateDevice
import org.kde.kdeconnect.ui.navigateOverview
import org.kde.kdeconnect.ui.navigateSettings
import org.kde.kdeconnect.ui.pushSingleTop

private const val SCREEN_TRANSITION_DURATION_MS = 300
private const val PLAYER_TRANSITION_DURATION_MS = 500

/**
 * The player grows out of the card on the device screen and shrinks back into it. The shared elements
 * do the moving, so the screens themselves stay put until that has finished.
 */
private fun playerScreenTransition(): ContentTransform =
    // Fading to almost opaque keeps the screen underneath on show for as long as the morph lasts
    EnterTransition.None togetherWith fadeOut(tween(PLAYER_TRANSITION_DURATION_MS), targetAlpha = 0.99f)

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

@OptIn(ExperimentalSharedTransitionApi::class)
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

    val currentDestination = backStack.lastOrNull() as? MainDestination
    val fabMenuState = remember { KdeFabMenuState() }
    val showBottomBar = currentDestination is OverviewDestination ||
        currentDestination is SettingsDestination ||
        currentDestination is AboutDestination

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onStart()
    }

    val navigateOverview: () -> Unit = {
        viewModel.saveSelectedDevice(null)
        backStack.navigateOverview()
    }
    val navigateDevice: (String) -> Unit = { deviceId ->
        viewModel.saveSelectedDevice(deviceId)
        backStack.navigateDevice(deviceId)
    }
    val navigateSettings: () -> Unit = {
        backStack.navigateSettings()
    }
    val navigateAbout: () -> Unit = {
        backStack.navigateAbout()
    }
    val closePlayer: () -> Unit = {
        if (backStack.lastOrNull() is PlayerDestination) backStack.removeLastOrNull()
    }

    val fabMenuItems = fabMenuState.items
    val showFabMenu = currentDestination is OverviewDestination && fabMenuItems.isNotEmpty()
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(currentDestination) {
        fabMenuExpanded = false
    }
    BackHandler(enabled = fabMenuExpanded) { fabMenuExpanded = false }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            val entryDecorators: List<NavEntryDecorator<NavKey>> = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            )
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    NavDisplay(
                        backStack = backStack,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        modifier = Modifier.fillMaxSize(),
                        entryDecorators = entryDecorators,
                        transitionSpec = { verticalScreenTransition() },
                        popTransitionSpec = { verticalScreenTransition() },
                        predictivePopTransitionSpec = { _ -> verticalScreenTransition() },
                        entryProvider = entryProvider<NavKey> {
                            entry<OverviewDestination> {
                                PairingRoute(
                                    onDeviceClick = { device -> navigateDevice(device.deviceId) },
                                    permissionsVersion = permissionsVersion,
                                    fabMenuState = fabMenuState,
                                )
                            }
                            entry<DeviceDestination> { destination ->
                                DeviceRoute(
                                    deviceId = destination.deviceId,
                                    onNavigateToOverview = navigateOverview,
                                    onOpenPlayer = { playerName ->
                                        backStack.pushSingleTop(PlayerDestination(destination.deviceId, playerName))
                                    },
                                )
                            }
                            entry<PlayerDestination>(
                                metadata = NavDisplay.transitionSpec { playerScreenTransition() } +
                                    NavDisplay.popTransitionSpec { playerScreenTransition() } +
                                    NavDisplay.predictivePopTransitionSpec { playerScreenTransition() },
                            ) { destination ->
                                PlayerRoute(
                                    deviceId = destination.deviceId,
                                    playerName = destination.playerName,
                                    onBack = closePlayer,
                                )
                            }
                            entry<SettingsDestination> {
                                SettingsRoute()
                            }
                            entry<AboutDestination> {
                                AboutRoute()
                            }
                        },
                    )
                }
            }

            // Overlay: the navigation toolbar floats over the content, with the FAB menu beside it.
            KdeFabMenuScrim(
                expanded = fabMenuExpanded,
                onDismiss = { fabMenuExpanded = false },
            )
            AnimatedVisibility(
                visible = showBottomBar,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            ) {
                // Toolbar and FAB are one centred group, so they stay together on wide windows.
                KdeFloatingNavigationLayout(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    toolbar = {
                        KdeBottomNavigationBar(
                            currentDestination = currentDestination,
                            onOverviewClick = navigateOverview,
                            onSettingsClick = navigateSettings,
                            onAboutClick = navigateAbout,
                        )
                    },
                    fabMenu = {
                        if (showFabMenu) {
                            KdeFabMenu(
                                items = fabMenuItems,
                                expanded = fabMenuExpanded,
                                onExpandedChange = { fabMenuExpanded = it },
                            )
                        }
                    },
                )
            }
        }
    }
}
