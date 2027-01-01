/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.routes

/** The main destinations. Each one keeps its own back stack, which always starts at [root]. */
enum class MainTab(val root: RouteMain) {
    Devices(RouteMain.Devices),
    Settings(RouteMain.Settings),
    About(RouteMain.About),
}
