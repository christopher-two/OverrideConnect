/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/**
 * @param onSendFiles opens the screen to choose files for a device, which is still an activity of its plugin
 * @param onControlMedia opens the media controls of a device, which is still an activity of its plugin
 */
fun EntryProviderScope<RouteMain>.deviceListEntry(
    navigationController: NavigationController,
    viewModel: @Composable () -> DeviceListViewModel,
    onSendFiles: (deviceId: String) -> Unit,
    onControlMedia: (deviceId: String) -> Unit,
) {
    entry<RouteMain.Devices> {
        DeviceListRoot(
            viewModel = viewModel(),
            paddingValues = LocalShellPadding.current,
            onOpenDevice = navigationController::showDevice,
            onOpenCustomDevices = navigationController::showCustomDevices,
            onOpenTrustedNetworks = navigationController::showTrustedNetworks,
            onSendFiles = onSendFiles,
            onControlMedia = onControlMedia,
        )
    }
}
