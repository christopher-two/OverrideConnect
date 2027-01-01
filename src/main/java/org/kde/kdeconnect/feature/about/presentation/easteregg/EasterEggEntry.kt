/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.easteregg

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.feature.navigation.routes.RouteApp

fun EntryProviderScope<RouteApp>.easterEggEntry() {
    entry<RouteApp.EasterEgg> { EasterEggScreen() }
}
