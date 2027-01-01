/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device


/** Names what a plugin offers, to tell it apart without having the plugin at hand. */
object PluginToolId {

    fun ofButton(pluginKey: String, index: Int): String = "button/$pluginKey/$index"

    fun ofMenuEntry(pluginKey: String, index: Int): String = "entry/$pluginKey/$index"

    /** Returns what [device] offers under that name, or null if it no longer does. */
    fun find(device: Device, toolId: String): PluginToolTarget? {
        val (kind, pluginKey, index) = toolId.split('/').takeIf { it.size == 3 } ?: return null
        val plugin = device.loadedPlugins[pluginKey] ?: return null
        val position = index.toIntOrNull() ?: return null
        return when (kind) {
            "button" -> plugin.getUiButtons().getOrNull(position)?.target
            "entry" -> plugin.getUiMenuEntries().getOrNull(position)?.target
            else -> null
        }
    }
}
