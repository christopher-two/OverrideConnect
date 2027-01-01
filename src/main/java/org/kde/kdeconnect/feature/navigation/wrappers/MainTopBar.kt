/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.theme.MotionTokens
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ShellTopBar
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigationState
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain
import org.kde.kdeconnect.feature.navigation.routes.hasTopBar
import org.kde.kdeconnect.feature.navigation.routes.subtitleRes
import org.kde.kdeconnect.feature.navigation.routes.titleRes

/** The bar of the screen on show, in the same place for every screen. */
@Composable
internal fun MainTopBar(
    state: MainNavigationState,
    chromeOf: (MainTab, RouteMain) -> ScreenChrome?,
    onBack: () -> Unit,
) {
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            // Two opaque bars: the old one waits below, or the content would show through both
            val exitAlpha = if (targetState.currentRoute.hasTopBar) 0.99f else 0f
            fadeIn(tween(MotionTokens.TAB)) togetherWith
                fadeOut(tween(MotionTokens.TAB), targetAlpha = exitAlpha) using null
        },
        contentKey = { it.currentTab to it.currentRoute },
        label = "MainTopBar",
    ) { barState ->
        // While it leaves, the bar still belongs to the screen and the tab that it had
        val route = barState.currentRoute
        if (route.hasTopBar) {
            val chrome = chromeOf(barState.currentTab, route) ?: ScreenChrome()
            ShellTopBar(
                chrome = chrome.copy(
                    title = chrome.title ?: route.titleRes?.let { stringResource(it) },
                    subtitle = chrome.subtitle ?: route.subtitleRes?.let { stringResource(it) },
                ),
                onBack = onBack.takeIf { !barState.isAtTabRoot },
            )
        }
    }
}
