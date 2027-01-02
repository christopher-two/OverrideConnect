/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.navigation

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.app.di.viewmodels.AboutViewModelsImpl
import org.kde.kdeconnect.app.di.viewmodels.PluginSettingsViewModelsImpl
import org.kde.kdeconnect.app.di.viewmodels.RemoteInputViewModelsImpl
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.feature.about.presentation.aboutEntry
import org.kde.kdeconnect.feature.customdevices.presentation.customDevicesEntry
import org.kde.kdeconnect.feature.device.presentation.deviceEntry
import org.kde.kdeconnect.feature.devicelist.presentation.deviceListEntry
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain
import org.kde.kdeconnect.feature.pluginlist.presentation.pluginListEntry
import org.kde.kdeconnect.feature.pluginsettings.presentation.permission.PluginPermissionDialog
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.pluginSettingsEntry
import org.kde.kdeconnect.feature.presenter.presentation.presenterEntry
import org.kde.kdeconnect.feature.remoteinput.presentation.remoteInputEntries
import org.kde.kdeconnect.feature.runcommand.presentation.commands.runCommandEntry
import org.kde.kdeconnect.feature.settings.presentation.settingsEntry
import org.kde.kdeconnect.feature.trustednetworks.presentation.trustedNetworksEntry
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The routes of the main shell.
 *
 * @param onRunTool does what a plugin offers, by the name that [PluginToolId] gives it
 */
internal fun EntryProviderScope<RouteMain>.mainEntries(
    navigationController: NavigationController,
    onRunTool: (deviceId: String, toolId: String) -> Unit,
    onOpenTool: (deviceId: String, screen: ToolScreen) -> Unit,
    onTrustedNetworksClosed: () -> Unit,
) {
    deviceListEntry(
        navigationController = navigationController,
        viewModel = { koinViewModel() },
        onSendFiles = { deviceId -> onOpenTool(deviceId, ToolScreen.SendFiles) },
        onControlMedia = { deviceId -> onOpenTool(deviceId, ToolScreen.Player) },
    )
    deviceEntry(
        navigationController = navigationController,
        viewModel = { deviceId -> koinViewModel { parametersOf(deviceId) } },
        onRunTool = onRunTool,
        permissionDialog = { deviceId, plugin, onFinished ->
            PluginPermissionDialog(
                viewModel = koinViewModel(),
                deviceId = deviceId,
                pluginKey = plugin.key,
                isOptional = plugin.isOptional,
                onOpenPluginSettings = { navigationController.showPluginSettings(deviceId, plugin.key) },
                onFinished = onFinished,
            )
        },
    )
    runCommandEntry(navigationController) { deviceId -> koinViewModel { parametersOf(deviceId) } }
    presenterEntry(navigationController) { deviceId -> koinViewModel { parametersOf(deviceId) } }
    remoteInputEntries(navigationController, RemoteInputViewModelsImpl)
    pluginListEntry(navigationController) { deviceId -> koinViewModel { parametersOf(deviceId) } }
    pluginSettingsEntry(navigationController, PluginSettingsViewModelsImpl)
    customDevicesEntry { koinViewModel() }
    trustedNetworksEntry(viewModel = { koinViewModel() }, onClosed = onTrustedNetworksClosed)
    settingsEntry(navigationController) { koinViewModel() }
    aboutEntry(navigationController, AboutViewModelsImpl)
}
