/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.deeplink

import org.kde.kdeconnect.core.device.ToolScreen

/** A place that can be opened from outside of the app. */
sealed interface LaunchTarget {

    data object Devices : LaunchTarget

    data class Device(val deviceId: String) : LaunchTarget

    data class Tool(val deviceId: String, val screen: ToolScreen, val playerName: String) : LaunchTarget
    data class PluginSettings(val deviceId: String, val pluginKey: String) : LaunchTarget
}
