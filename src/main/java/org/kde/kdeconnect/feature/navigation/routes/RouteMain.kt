/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The screens inside the main shell. */
@Serializable
sealed interface RouteMain : NavKey {

    @Serializable
    data object Devices : RouteMain

    @Serializable
    data class Device(val deviceId: String) : RouteMain

    @Serializable
    data class PluginList(val deviceId: String) : RouteMain

    @Serializable
    data class PluginSettings(val deviceId: String, val pluginKey: String) : RouteMain

    @Serializable
    data class RunCommand(val deviceId: String) : RouteMain

    @Serializable
    data class Presenter(val deviceId: String) : RouteMain

    @Serializable
    data class RemoteInput(val deviceId: String) : RouteMain

    @Serializable
    data class ComposeText(val deviceId: String) : RouteMain

    @Serializable
    data class Bigscreen(val deviceId: String) : RouteMain

    @Serializable
    data class Digitizer(val deviceId: String) : RouteMain

    @Serializable
    data object TrustedNetworks : RouteMain

    @Serializable
    data object CustomDevices : RouteMain

    @Serializable
    data object Settings : RouteMain

    @Serializable
    data object About : RouteMain

    @Serializable
    data object Licenses : RouteMain
}
