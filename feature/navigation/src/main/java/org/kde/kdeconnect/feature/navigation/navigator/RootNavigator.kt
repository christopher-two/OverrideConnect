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
import org.kde.kdeconnect.feature.navigation.routes.RouteApp

/** Owns the back stack of the whole window, which never gets empty. */
class RootNavigator {

    private val _backStack = MutableStateFlow<List<RouteApp>>(listOf(RouteApp.Main))
    val backStack: StateFlow<List<RouteApp>> = _backStack.asStateFlow()

    val currentRoute: RouteApp
        get() = _backStack.value.last()

    fun navigateTo(route: RouteApp) = _backStack.update { stack ->
        if (stack.last() == route) stack else stack + route
    }

    fun replaceWith(route: RouteApp) {
        _backStack.value = listOf(route)
    }

    /** Returns false if only the first screen is left. */
    fun back(): Boolean {
        while (true) {
            val current = _backStack.value
            if (current.size == 1) return false
            if (_backStack.compareAndSet(current, current.dropLast(1))) return true
        }
    }

    fun restore(stack: List<RouteApp>) {
        require(stack.isNotEmpty()) { "There has to be a screen to show" }
        _backStack.value = stack
    }
}
