/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.adaptive

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val WideMinWidth = 600.dp
private val RoomyMinWidth = 1200.dp
private val SideNavigationWidth = 264.dp
private val RoomySideNavigationWidth = 320.dp

/** Depends on the space of the window and not on the device, so it also fits split screen. */
fun navigationLayoutFor(width: Dp, height: Dp): NavigationLayout = when {
    width < WideMinWidth || width < height -> NavigationLayout.Compact
    width < RoomyMinWidth -> NavigationLayout.Wide(SideNavigationWidth)
    else -> NavigationLayout.Wide(RoomySideNavigationWidth)
}
