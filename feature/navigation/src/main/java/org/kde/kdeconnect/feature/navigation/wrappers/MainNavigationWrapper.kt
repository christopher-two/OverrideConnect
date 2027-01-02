/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import org.kde.kdeconnect.core.ui.shell.LocalScreenChromeRegistry
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.core.ui.shell.LocalSnackbarHostState
import org.kde.kdeconnect.core.ui.shell.ScreenChromeRegistry
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigationState
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/** Shows the screens of the active tab inside of the main shell. */
@Composable
internal fun MainNavigationWrapper(
    state: MainNavigationState,
    entries: List<NavEntry<RouteMain>>,
    navigationController: NavigationController,
) {
    val chromeRegistry = remember { ScreenChromeRegistry() }
    val snackbarHostState = remember { SnackbarHostState() }

    MainShell(
        state = state,
        chromeOf = { tab, route -> chromeRegistry[entryKeyOf(tab, route)] },
        snackbarHostState = snackbarHostState,
        onTabClick = navigationController::selectTab,
        onBack = { navigationController.back() },
    ) { paddingValues ->
        CompositionLocalProvider(
            LocalScreenChromeRegistry provides chromeRegistry,
            LocalSnackbarHostState provides snackbarHostState,
            LocalShellPadding provides paddingValues,
        ) {
            NavDisplay(
                entries = entries,
                modifier = Modifier.fillMaxSize(),
                onBack = { navigationController.back() },
                transitionSpec = {
                    if (initialState.tab == targetState.tab) pushTransition() else tabTransition()
                },
                popTransitionSpec = {
                    if (initialState.tab == targetState.tab) popTransition() else tabTransition()
                },
                predictivePopTransitionSpec = {
                    if (initialState.tab == targetState.tab) popTransition() else tabTransition()
                },
            )
        }
    }
}
