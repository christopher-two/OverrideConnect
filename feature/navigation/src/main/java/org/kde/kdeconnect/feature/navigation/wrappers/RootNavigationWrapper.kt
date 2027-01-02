/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import org.kde.kdeconnect.core.ui.transition.LocalSharedTransitionScope
import org.kde.kdeconnect.core.ui.transition.LocalWindowTransitionScope
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.kde.kdeconnect.feature.navigation.routes.RouteApp
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/**
 * Shows what fills the window: the main shell, or a screen that covers it.
 *
 * @param rootEntries the screens that cover the shell
 * @param mainEntries the screens inside of the shell
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RootNavigationWrapper(
    rootNavigator: RootNavigator,
    mainNavigator: MainNavigator,
    navigationController: NavigationController,
    rootEntries: EntryProviderScope<RouteApp>.() -> Unit,
    mainEntries: EntryProviderScope<RouteMain>.() -> Unit,
) {
    val backStack by rootNavigator.backStack.collectAsStateWithLifecycle()
    val mainState by mainNavigator.state.collectAsStateWithLifecycle()
    val shellEntries = rememberMainEntries(
        state = mainState,
        entryProvider = remember { entryProvider { mainEntries() } },
    )

    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.fillMaxSize(),
                onBack = { navigationController.back() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    remember { windowTransitionDecorator() },
                ),
                sharedTransitionScope = this,
                transitionSpec = { pushTransition() },
                popTransitionSpec = { popTransition() },
                predictivePopTransitionSpec = { popTransition() },
                entryProvider = entryProvider {
                    entry<RouteApp.Main> {
                        MainNavigationWrapper(
                            state = mainState,
                            entries = shellEntries,
                            navigationController = navigationController,
                        )
                    }
                    rootEntries()
                },
            )
        }
    }
}

/** Both ends of a shared element need it: the screen that opens and the one that was there. */
private fun windowTransitionDecorator() = NavEntryDecorator<RouteApp>(
    decorate = { entry ->
        CompositionLocalProvider(
            LocalWindowTransitionScope provides LocalNavAnimatedContentScope.current,
        ) {
            entry.Content()
        }
    },
)
