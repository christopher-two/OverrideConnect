/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginCategory
import org.kde.kdeconnect.feature.pluginlist.pluginSummary

class GroupPluginsUseCaseTest {

    private fun group(vararg keys: String) =
        GroupPluginsUseCase()(keys.map(::pluginSummary)).map { section -> section.category to section.plugins.map { it.key } }

    @Test
    fun putsEachPluginInItsPlace() {
        assertEquals(
            listOf(
                PluginCategory.Control to listOf(PluginKeys.MOUSEPAD, PluginKeys.MPRIS),
                PluginCategory.Reach to listOf(PluginKeys.SFTP),
                PluginCategory.Other to listOf("New", PluginKeys.BATTERY),
            ),
            group("New", PluginKeys.MPRIS, PluginKeys.SFTP, PluginKeys.BATTERY, PluginKeys.MOUSEPAD),
        )
    }

    @Test
    fun leavesOutTheEmptySections() {
        assertEquals(emptyList<Any>(), group())
        assertEquals(listOf(PluginCategory.Sync to listOf(PluginKeys.SHARE)), group(PluginKeys.SHARE))
    }
}
