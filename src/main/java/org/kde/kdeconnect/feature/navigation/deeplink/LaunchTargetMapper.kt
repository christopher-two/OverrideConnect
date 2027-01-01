/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.deeplink

/** Returns null if [request] doesn't ask for any place in particular. */
fun launchTargetFor(request: LaunchRequest, isKnownDevice: (String) -> Boolean): LaunchTarget? = when {
    request.asksForDeviceList -> LaunchTarget.Devices
    request.deviceId == null -> null
    request.rejectsPairing || !isKnownDevice(request.deviceId) -> LaunchTarget.Devices
    request.tool != null -> LaunchTarget.Tool(request.deviceId, request.tool, request.playerName.orEmpty())
    request.pluginKey != null -> LaunchTarget.PluginSettings(request.deviceId, request.pluginKey)
    else -> LaunchTarget.Device(request.deviceId)
}
