/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** What fills the whole window: the main shell and the screens that cover it. */
@Serializable
sealed interface RouteApp : NavKey {

    @Serializable
    data object Main : RouteApp

    @Serializable
    data class Player(val deviceId: String, val playerName: String) : RouteApp

    @Serializable
    data object EasterEgg : RouteApp
}
