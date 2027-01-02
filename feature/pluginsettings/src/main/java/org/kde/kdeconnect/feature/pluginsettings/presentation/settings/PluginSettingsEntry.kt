/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.core.ui.shell.LocalSnackbarHostState
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain
import org.kde.kdeconnect.feature.pluginsettings.presentation.PluginSettingsViewModels

fun EntryProviderScope<RouteMain>.pluginSettingsEntry(
    navigationController: NavigationController,
    viewModels: PluginSettingsViewModels,
) {
    entry<RouteMain.PluginSettings> { route ->
        PluginSettingsRoot(
            deviceId = route.deviceId,
            pluginKey = route.pluginKey,
            viewModels = viewModels,
            paddingValues = LocalShellPadding.current,
            snackbarHostState = LocalSnackbarHostState.current,
            onClose = { navigationController.back() },
        )
    }
}
