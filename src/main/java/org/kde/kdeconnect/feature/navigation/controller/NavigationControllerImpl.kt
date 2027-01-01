/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.controller

import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteApp
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

class NavigationControllerImpl(
    private val rootNavigator: RootNavigator,
    private val mainNavigator: MainNavigator,
) : NavigationController {

    override fun selectTab(tab: MainTab) = inMainShell { selectTab(tab) }

    override fun showDevices() = inMainShell { replaceTab(MainTab.Devices) }

    override fun showDevice(deviceId: String) =
        inMainShell { replaceTab(MainTab.Devices, RouteMain.Device(deviceId)) }

    override fun showPluginList(deviceId: String) =
        inMainShell { navigateTo(RouteMain.PluginList(deviceId)) }

    override fun showPluginSettings(deviceId: String, pluginKey: String) =
        inMainShell { navigateTo(RouteMain.PluginSettings(deviceId, pluginKey)) }

    override fun showRunCommand(deviceId: String) = inMainShell { navigateTo(RouteMain.RunCommand(deviceId)) }

    override fun showPresenter(deviceId: String) = inMainShell { navigateTo(RouteMain.Presenter(deviceId)) }

    override fun showRemoteInput(deviceId: String) = inMainShell { navigateTo(RouteMain.RemoteInput(deviceId)) }

    override fun showComposeText(deviceId: String) = inMainShell { navigateTo(RouteMain.ComposeText(deviceId)) }

    override fun showBigscreen(deviceId: String) = inMainShell { navigateTo(RouteMain.Bigscreen(deviceId)) }

    override fun showDigitizer(deviceId: String) = inMainShell { navigateTo(RouteMain.Digitizer(deviceId)) }

    override fun showTrustedNetworks() = inMainShell { navigateTo(RouteMain.TrustedNetworks) }

    override fun showCustomDevices() = inMainShell { navigateTo(RouteMain.CustomDevices) }

    override fun showLicenses() = inMainShell { navigateTo(RouteMain.Licenses) }

    override fun showPlayer(deviceId: String, playerName: String) =
        rootNavigator.navigateTo(RouteApp.Player(deviceId, playerName))

    override fun showEasterEgg() = rootNavigator.navigateTo(RouteApp.EasterEgg)

    // What covers the shell goes first: the back stack of the shell isn't on show until then
    override fun back(): Boolean = rootNavigator.back() || mainNavigator.back()

    private fun inMainShell(navigate: MainNavigator.() -> Unit) {
        rootNavigator.replaceWith(RouteApp.Main)
        mainNavigator.navigate()
    }
}
