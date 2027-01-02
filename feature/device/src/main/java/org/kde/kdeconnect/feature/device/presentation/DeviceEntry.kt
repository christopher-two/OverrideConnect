/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/**
 * @param onRunTool does what a plugin offers, which the plugin itself knows how to do
 * @param permissionDialog explains what a plugin needs a permission for, and asks for it. It has to
 * call onFinished when it's done.
 */
fun EntryProviderScope<RouteMain>.deviceEntry(
    navigationController: NavigationController,
    viewModel: @Composable (deviceId: String) -> DeviceViewModel,
    onRunTool: (deviceId: String, toolId: String) -> Unit,
    permissionDialog: @Composable (deviceId: String, plugin: RestrictedPlugin, onFinished: () -> Unit) -> Unit,
) {
    entry<RouteMain.Device> { route ->
        DeviceRoot(
            viewModel = viewModel(route.deviceId),
            paddingValues = LocalShellPadding.current,
            onClose = navigationController::showDevices,
            onOpenPlayer = { playerName -> navigationController.showPlayer(route.deviceId, playerName) },
            onOpenPluginList = { navigationController.showPluginList(route.deviceId) },
            onRunTool = { toolId -> onRunTool(route.deviceId, toolId) },
            permissionDialog = { plugin, onFinished -> permissionDialog(route.deviceId, plugin, onFinished) },
        )
    }
}
