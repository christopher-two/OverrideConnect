/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.controller

import org.kde.kdeconnect.feature.navigation.routes.MainTab

/** The only way to move around the app. Each function also brings up the container of its screen. */
interface NavigationController {

    /** Shows [tab] as it was left, or its root if it's the active one. */
    fun selectTab(tab: MainTab)

    fun showDevices()

    /** Going back from the device leads to the list, whatever was on show before. */
    fun showDevice(deviceId: String)

    fun showPluginList(deviceId: String)

    fun showPluginSettings(deviceId: String, pluginKey: String)

    fun showRunCommand(deviceId: String)

    fun showPresenter(deviceId: String)

    fun showRemoteInput(deviceId: String)

    fun showComposeText(deviceId: String)

    fun showBigscreen(deviceId: String)

    fun showDigitizer(deviceId: String)

    fun showTrustedNetworks()

    fun showCustomDevices()

    fun showLicenses()

    fun showPlayer(deviceId: String, playerName: String)

    fun showEasterEgg()

    /** Returns false if there is nothing to go back to, and so the system has to handle it. */
    fun back(): Boolean
}
