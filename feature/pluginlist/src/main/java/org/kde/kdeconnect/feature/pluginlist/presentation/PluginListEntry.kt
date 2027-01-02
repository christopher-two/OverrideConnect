/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

fun EntryProviderScope<RouteMain>.pluginListEntry(
    navigationController: NavigationController,
    viewModel: @Composable (deviceId: String) -> PluginListViewModel,
) {
    entry<RouteMain.PluginList> { route ->
        PluginListRoot(
            viewModel = viewModel(route.deviceId),
            paddingValues = LocalShellPadding.current,
            onOpenPlugin = { pluginKey -> navigationController.showPluginSettings(route.deviceId, pluginKey) },
            onClose = { navigationController.back() },
        )
    }
}
