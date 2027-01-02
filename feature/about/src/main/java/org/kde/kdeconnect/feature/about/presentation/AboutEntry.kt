/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.about.presentation.about.AboutRoot
import org.kde.kdeconnect.feature.about.presentation.licenses.LicensesRoot
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

fun EntryProviderScope<RouteMain>.aboutEntry(
    navigationController: NavigationController,
    viewModels: AboutViewModels,
) {
    entry<RouteMain.About> {
        AboutRoot(
            viewModel = viewModels.about(),
            paddingValues = LocalShellPadding.current,
            onOpenLicenses = navigationController::showLicenses,
            onOpenEasterEgg = navigationController::showEasterEgg,
        )
    }
    entry<RouteMain.Licenses> {
        LicensesRoot(viewModel = viewModels.licenses(), paddingValues = LocalShellPadding.current)
    }
}
