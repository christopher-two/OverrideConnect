/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.navigation

import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.feature.navigation.controller.NavigationController

/** Shows the screen of a tool. The ones that aren't part of the app come in [onSendFiles]. */
internal fun NavigationController.openTool(
    screen: ToolScreen,
    deviceId: String,
    playerName: String = "",
    onSendFiles: () -> Unit = {},
) = when (screen) {
    ToolScreen.RunCommand -> showRunCommand(deviceId)
    ToolScreen.Presenter -> showPresenter(deviceId)
    ToolScreen.RemoteInput -> showRemoteInput(deviceId)
    ToolScreen.Bigscreen -> showBigscreen(deviceId)
    ToolScreen.Digitizer -> showDigitizer(deviceId)
    ToolScreen.Player -> showPlayer(deviceId, playerName)
    ToolScreen.SendFiles -> onSendFiles()
}
