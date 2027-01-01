/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/** Owns the back stacks of the main shell. */
class MainNavigator {

    private val _state = MutableStateFlow(MainNavigationState())
    val state: StateFlow<MainNavigationState> = _state.asStateFlow()

    /** Opens [route] on top of the active tab, unless it's the one on show. */
    fun navigateTo(route: RouteMain) = _state.update { state ->
        if (state.currentRoute == route) {
            state
        } else {
            state.withStack(state.currentTab, state.stackOf(state.currentTab) + route)
        }
    }

    /** Shows [tab] as it was left. Choosing the active tab again goes back to its root. */
    fun selectTab(tab: MainTab) = _state.update { state ->
        if (state.currentTab == tab) state.withStack(tab, listOf(tab.root)) else state.copy(currentTab = tab)
    }

    /** Shows [tab] with only [routes] over its root. */
    fun replaceTab(tab: MainTab, vararg routes: RouteMain) = _state.update { state ->
        state.withStack(tab, listOf(tab.root) + routes)
    }

    /**
     * Goes back within the tab, or from the root of another tab to the devices.
     * Returns false if there is nowhere to go back to.
     */
    fun back(): Boolean {
        while (true) {
            val current = _state.value
            val previous = previousOf(current) ?: return false
            if (_state.compareAndSet(current, previous)) return true
        }
    }

    fun restore(state: MainNavigationState) {
        _state.value = state
    }

    private fun previousOf(state: MainNavigationState): MainNavigationState? = when {
        !state.isAtTabRoot -> state.withStack(state.currentTab, state.stackOf(state.currentTab).dropLast(1))
        state.currentTab != MainTab.Devices -> state.copy(currentTab = MainTab.Devices)
        else -> null
    }
}
