/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.usecase

import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginCategory
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSection
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSummary

/** Puts together the plugins that are used for something similar. */
class GroupPluginsUseCase {

    operator fun invoke(plugins: List<PluginSummary>): List<PluginSection> {
        val pluginsByKey = plugins.associateBy { it.key }
        val known = PLUGINS_BY_CATEGORY.map { (category, keys) ->
            PluginSection(category, keys.mapNotNull(pluginsByKey::get))
        }
        val knownKeys = PLUGINS_BY_CATEGORY.values.flatten().toSet()
        val other = PluginSection(PluginCategory.Other, plugins.filterNot { it.key in knownKeys })
        return (known + other).filter { it.plugins.isNotEmpty() }
    }

    private companion object {
        val PLUGINS_BY_CATEGORY = mapOf(
            PluginCategory.Control to listOf(
                PluginKeys.MOUSEPAD,
                PluginKeys.MPRIS,
                PluginKeys.RUN_COMMAND,
                PluginKeys.PRESENTER,
            ),
            PluginCategory.Sync to listOf(
                PluginKeys.NOTIFICATIONS,
                PluginKeys.CLIPBOARD,
                PluginKeys.SHARE,
                PluginKeys.CONTACTS,
            ),
            PluginCategory.Reach to listOf(
                PluginKeys.FIND_MY_PHONE,
                PluginKeys.SFTP,
                PluginKeys.REMOTE_KEYBOARD_IME,
            ),
        )
    }
}
