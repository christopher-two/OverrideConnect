/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.components.pluginIcon
import org.kde.kdeconnect.feature.device.domain.model.PluginTool

internal val PluginTool.icon: ImageVector
    get() = when (pluginKey) {
        PluginKeys.FIND_REMOTE_DEVICE -> AppIcons.NotificationsActive
        PluginKeys.PING -> AppIcons.WifiTethering
        PluginKeys.SHARE -> AppIcons.Share
        // For a TV it offers two: the touchpad and then a remote
        PluginKeys.MOUSEPAD -> if (id == PluginToolId.ofButton(pluginKey, 1)) {
            AppIcons.SettingsRemote
        } else {
            pluginIcon(pluginKey)
        }
        else -> pluginIcon(pluginKey)
    }
