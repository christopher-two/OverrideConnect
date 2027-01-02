/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp

/**
 * Places the navigation toolbar and the FAB menu next to each other, centred as a group. The menu
 * is wider than its button when open and grows towards the start, so it is positioned by its end.
 */
@Composable
fun FloatingNavigationLayout(
    toolbar: @Composable () -> Unit,
    fabMenu: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        contents = listOf(toolbar, fabMenu),
        modifier = modifier.fillMaxWidth(),
    ) { (toolbarMeasurables, fabMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val bar = toolbarMeasurables.firstOrNull()?.measure(loose)
        val menu = fabMeasurables.firstOrNull()?.measure(loose)

        val barWidth = bar?.width ?: 0
        val barBottom = NavigationBottomPadding.roundToPx()
        val menuPadding = FabMenuPadding.roundToPx()
        val gap = NavigationGap.roundToPx()
        val buttonWidth = if (menu != null) FabSize.roundToPx() else 0
        val groupWidth = barWidth + if (menu != null) gap + buttonWidth else 0

        val width = constraints.maxWidth
        val height = maxOf((bar?.height ?: 0) + barBottom, menu?.height ?: 0)
        val start = ((width - groupWidth) / 2).coerceAtLeast(0)

        layout(width, height) {
            bar?.placeRelative(start, height - barBottom - bar.height)
            menu?.let {
                // The menu keeps its own padding around the button.
                val end = (start + groupWidth + menuPadding).coerceAtMost(width)
                it.placeRelative(end - it.width, height - it.height)
            }
        }
    }
}

/** Centres the toolbar (64dp) on the medium FAB (80dp plus the menu's 16dp bottom padding). */
private val NavigationBottomPadding = 24.dp
private val NavigationGap = 8.dp
private val FabSize = 80.dp
private val FabMenuPadding = 16.dp
