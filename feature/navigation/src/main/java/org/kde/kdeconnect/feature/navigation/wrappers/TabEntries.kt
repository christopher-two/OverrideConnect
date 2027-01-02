/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import org.kde.kdeconnect.core.ui.shell.LocalScreenChromeOwner
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigationState
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain
import org.kde.kdeconnect.feature.navigation.routes.hasTopBar

private const val TAB_METADATA = "tab"

/** The same route can be open in two tabs, and they are two screens with a state each. */
internal fun entryKeyOf(tab: MainTab, route: RouteMain): String = "${tab.name}:$route"

internal val Scene<*>.tab: Any?
    get() = entries.lastOrNull()?.metadata?.get(TAB_METADATA)

/**
 * The screens to show in the main shell, last on top. Going back from another tab leads to the
 * devices, so that stack is always below. The entries of every tab are kept, and so is their state.
 *
 * Call it where it stays in the composition while something covers the shell.
 */
@Composable
internal fun rememberMainEntries(
    state: MainNavigationState,
    entryProvider: (RouteMain) -> NavEntry<RouteMain>,
): List<NavEntry<RouteMain>> {
    val entriesByTab = MainTab.entries.associateWith { tab ->
        key(tab) { rememberTabEntries(tab, state.stackOf(tab), entryProvider) }
    }
    return when (state.currentTab) {
        MainTab.Devices -> emptyList()
        else -> entriesByTab.getValue(MainTab.Devices)
    } + entriesByTab.getValue(state.currentTab)
}

@Composable
private fun rememberTabEntries(
    tab: MainTab,
    stack: List<RouteMain>,
    entryProvider: (RouteMain) -> NavEntry<RouteMain>,
): List<NavEntry<RouteMain>> = rememberDecoratedNavEntries(
    backStack = stack,
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
    ),
    entryProvider = { route ->
        val entry = entryProvider(route)
        val entryKey = entryKeyOf(tab, route)
        NavEntry(
            key = route,
            contentKey = entryKey,
            metadata = entry.metadata + (TAB_METADATA to tab),
        ) {
            ShellScreen(route = route, entryKey = entryKey) { entry.Content() }
        }
    },
)

/** Gives the screen its place in the shell, and a background to cover the one below with. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShellScreen(
    route: RouteMain,
    entryKey: String,
    content: @Composable () -> Unit,
) {
    // The one of the scaffold follows the screen that is arriving, which would move the one that leaves
    val topBarHeight = if (route.hasTopBar) TopAppBarDefaults.TopAppBarExpandedHeight else 0.dp
    val padding = PaddingValues(
        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + topBarHeight,
        bottom = LocalShellPadding.current.calculateBottomPadding(),
    )
    CompositionLocalProvider(
        LocalScreenChromeOwner provides entryKey,
        LocalShellPadding provides padding,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            content()
        }
    }
}
