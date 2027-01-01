/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.adaptive

import androidx.compose.ui.unit.Dp

/** How the main destinations are laid out. Both show the same back stacks. */
sealed interface NavigationLayout {

    /** A floating bar, on the main destinations only. */
    data object Compact : NavigationLayout

    /** A side panel that is always on show. */
    data class Wide(val sideNavigationWidth: Dp) : NavigationLayout
}
