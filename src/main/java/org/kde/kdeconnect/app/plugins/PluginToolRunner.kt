/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.plugins

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen

class PluginToolRunner(private val deviceRepository: DeviceRepository) {

    /** Does what [toolId] stands for, or returns the screen that has to be opened for it. */
    fun run(deviceId: String, toolId: String): ToolScreen? {
        val device = deviceRepository.getDevice(deviceId) ?: return null
        return when (val target = PluginToolId.find(device, toolId)) {
            is PluginToolTarget.Screen -> target.screen
            is PluginToolTarget.Action -> {
                target.run()
                null
            }
            null -> null
        }
    }
}
