/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

fun EntryProviderScope<RouteMain>.settingsEntry(navigationController: NavigationController) {
    entry<RouteMain.Settings> {
        SettingsRoot(
            paddingValues = LocalShellPadding.current,
            onOpenTrustedNetworks = navigationController::showTrustedNetworks,
            onOpenCustomDevices = navigationController::showCustomDevices,
        )
    }
}
