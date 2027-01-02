/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.deeplink

import org.kde.kdeconnect.core.device.ToolScreen

/** What an Intent asks the app to show, already read from its extras. */
data class LaunchRequest(
    val deviceId: String? = null,
    val asksForDeviceList: Boolean = false,
    val rejectsPairing: Boolean = false,
    /** What to open of the device, rather than the device itself. */
    val tool: ToolScreen? = null,
    val playerName: String? = null,
    /** The plugin of the device whose settings are wanted, rather than the device itself. */
    val pluginKey: String? = null,
)
