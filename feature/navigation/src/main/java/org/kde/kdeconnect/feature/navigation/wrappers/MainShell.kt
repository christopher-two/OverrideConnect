/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.core.designsystem.components.KdeFabMenu
import org.kde.kdeconnect.core.designsystem.components.KdeFabMenuItem
import org.kde.kdeconnect.core.designsystem.components.KdeFabMenuScrim
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ShellFab
import org.kde.kdeconnect.feature.navigation.adaptive.NavigationLayout
import org.kde.kdeconnect.feature.navigation.adaptive.navigationLayoutFor
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigationState
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/**
 * What surrounds the screens: the top bar, the main destinations and the FAB menu. The layout only
 * changes where those go, so [content] keeps its state when the window is resized.
 */
@Composable
internal fun MainShell(
    state: MainNavigationState,
    chromeOf: (MainTab, RouteMain) -> ScreenChrome?,
    snackbarHostState: SnackbarHostState,
    onTabClick: (MainTab) -> Unit,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val chrome = chromeOf(state.currentTab, state.currentRoute)
    val fabMenuItems = chrome?.fabMenuItems.orEmpty()
    val isFullscreen = chrome?.isFullscreen == true
    var isFabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.currentRoute) { isFabMenuExpanded = false }
    BackHandler(enabled = isFabMenuExpanded) { isFabMenuExpanded = false }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val layout = navigationLayoutFor(width = maxWidth, height = maxHeight)
        Row {
            if (layout is NavigationLayout.Wide && !isFullscreen) {
                SideNavigation(
                    currentTab = state.currentTab,
                    onTabClick = onTabClick,
                    width = layout.sideNavigationWidth,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    // The panel already leaves room for what is at its side
                    .then(
                        if (layout is NavigationLayout.Wide && !isFullscreen) {
                            Modifier.consumeWindowInsets(DrawerDefaults.windowInsets.only(WindowInsetsSides.Start))
                        } else {
                            Modifier
                        }
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                Scaffold(
                    topBar = {
                        if (!isFullscreen) MainTopBar(state = state, chromeOf = chromeOf, onBack = onBack)
                    },
                    floatingActionButton = { chrome?.fab?.let { ShellFab(it) } },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    content = content,
                )
                KdeFabMenuScrim(
                    expanded = isFabMenuExpanded,
                    onDismiss = { isFabMenuExpanded = false },
                )
                when (layout) {
                    NavigationLayout.Compact -> FloatingNavigation(
                        state = state,
                        onTabClick = onTabClick,
                        fabMenuItems = fabMenuItems,
                        isFabMenuExpanded = isFabMenuExpanded,
                        onFabMenuExpandedChange = { isFabMenuExpanded = it },
                    )
                    is NavigationLayout.Wide -> CornerFabMenu(
                        items = fabMenuItems,
                        isExpanded = isFabMenuExpanded,
                        onExpandedChange = { isFabMenuExpanded = it },
                    )
                }
            }
        }
    }
}

/** The bar floats over the main destinations only, with the FAB menu beside it. */
@Composable
private fun BoxScope.FloatingNavigation(
    state: MainNavigationState,
    onTabClick: (MainTab) -> Unit,
    fabMenuItems: List<KdeFabMenuItem>,
    isFabMenuExpanded: Boolean,
    onFabMenuExpandedChange: (Boolean) -> Unit,
) {
    AnimatedVisibility(
        visible = state.isAtTabRoot,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        // Bar and FAB are one centred group, so they stay together on roomy windows
        FloatingNavigationLayout(
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
            toolbar = {
                CompactNavigationBar(currentTab = state.currentTab, onTabClick = onTabClick)
            },
            fabMenu = {
                KdeFabMenu(
                    items = fabMenuItems,
                    expanded = isFabMenuExpanded,
                    onExpandedChange = onFabMenuExpandedChange,
                )
            },
        )
    }
}

/** With the destinations at the side, the FAB menu has the corner for itself. */
@Composable
private fun BoxScope.CornerFabMenu(
    items: List<KdeFabMenuItem>,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
) {
    AnimatedVisibility(
        visible = items.isNotEmpty(),
        modifier = Modifier.align(Alignment.BottomEnd),
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        KdeFabMenu(
            items = items,
            expanded = isExpanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
        )
    }
}
