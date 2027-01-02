/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import kotlinx.serialization.Serializable
import org.kde.kdeconnect.feature.navigation.routes.RouteApp

/** Every back stack, as it's kept while the process is gone. */
@Serializable
data class NavigationSnapshot(
    val root: List<RouteApp>,
    val main: MainNavigationState,
)
