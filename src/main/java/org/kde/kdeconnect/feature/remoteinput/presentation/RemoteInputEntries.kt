/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation

import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.device.PluginKeys
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteMain
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.BigscreenRoot
import org.kde.kdeconnect.feature.remoteinput.presentation.composetext.ComposeTextRoot
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.DigitizerRoot
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadRoot

fun EntryProviderScope<RouteMain>.remoteInputEntries(navigationController: NavigationController) {
    val close: () -> Unit = { navigationController.back() }
    entry<RouteMain.RemoteInput> { route ->
        TouchpadRoot(
            deviceId = route.deviceId,
            paddingValues = LocalShellPadding.current,
            onClose = close,
            onComposeText = { navigationController.showComposeText(route.deviceId) },
            onOpenSettings = { navigationController.showPluginSettings(route.deviceId, PluginKeys.MOUSEPAD) },
        )
    }
    entry<RouteMain.ComposeText> { route ->
        ComposeTextRoot(
            deviceId = route.deviceId,
            paddingValues = LocalShellPadding.current,
            onClose = close,
        )
    }
    entry<RouteMain.Bigscreen> { route ->
        BigscreenRoot(
            deviceId = route.deviceId,
            paddingValues = LocalShellPadding.current,
            onClose = close,
            onOpenTouchpad = { navigationController.showRemoteInput(route.deviceId) },
        )
    }
    entry<RouteMain.Digitizer> { route ->
        DigitizerRoot(
            deviceId = route.deviceId,
            paddingValues = LocalShellPadding.current,
            onClose = close,
            onOpenSettings = { navigationController.showPluginSettings(route.deviceId, PluginKeys.DIGITIZER) },
        )
    }
}
