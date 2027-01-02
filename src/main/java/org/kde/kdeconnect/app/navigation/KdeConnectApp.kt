/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.app.entry.SendFilesActivity
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.PluginToolRunner
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.kde.kdeconnect.feature.navigation.wrappers.RootNavigationWrapper
import org.koin.compose.koinInject

/** Puts the screens of every feature into the navigation. */
@Composable
fun KdeConnectApp(
    rootNavigator: RootNavigator,
    mainNavigator: MainNavigator,
    navigationController: NavigationController,
    pluginToolRunner: PluginToolRunner = koinInject(),
    refreshConnections: RefreshConnectionsUseCase = koinInject(),
    pictureLoader: RemotePictureLoader = koinInject(),
) {
    val activity = LocalActivity.current
    val coroutineScope = rememberCoroutineScope()
    val openTool: (String, ToolScreen) -> Unit = { deviceId, screen ->
        navigationController.openTool(
            screen = screen,
            deviceId = deviceId,
            onSendFiles = { activity?.startActivity(SendFilesActivity.createIntent(activity, deviceId)) },
        )
    }
    RootNavigationWrapper(
        rootNavigator = rootNavigator,
        mainNavigator = mainNavigator,
        navigationController = navigationController,
        rootEntries = { rootEntries(navigationController, pictureLoader) },
        mainEntries = {
            mainEntries(
                navigationController = navigationController,
                onRunTool = { deviceId, toolId ->
                    pluginToolRunner.run(deviceId, toolId)?.let { openTool(deviceId, it) }
                },
                onOpenTool = openTool,
                // What was trusted there decides who can connect here
                onTrustedNetworksClosed = { coroutineScope.launch { refreshConnections() } },
            )
        },
    )
}
