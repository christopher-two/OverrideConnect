/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.preferences

import io.mockk.every
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.plugins.R

class SettingKeysTest {

    private val keys = SettingKeys(MockContext.create { every { getString(any()) } answers { "res${firstArg<Int>()}" } })
    private val settings: List<PluginSetting> =
        SwitchSetting.entries + NumberSetting.entries + TextSetting.entries

    @Test
    fun eachSettingIsKeptApart() {
        settings.groupBy { it.pluginKey }.values.forEach { ofPlugin ->
            assertEquals(ofPlugin.size, ofPlugin.map(keys::of).toSet().size)
        }
    }

    @Test
    fun usesTheKeysThatThePluginsRead() {
        assertEquals("res${R.string.mpris_notification_key}", keys.of(SwitchSetting.PlayerNotification))
        assertEquals("mpris_lyrics_enabled", keys.of(SwitchSetting.Lyrics))
        assertEquals("share_destination_custom", keys.of(SwitchSetting.CustomShareFolder))
        assertEquals("telephony_blocked_numbers", keys.of(TextSetting.BlockedNumbers))
    }

    @Test
    fun knowsWhatIsNotOfOneDevice() {
        val ofWholeApp = settings.filter(keys::isOfWholeApp).toSet()
        val expected = setOf(
            SwitchSetting.Lyrics,
            SwitchSetting.FilmCatalog,
            SwitchSetting.CustomShareFolder,
            SwitchSetting.ShareNotification,
            TextSetting.ShareFolder,
        )
        assertEquals(expected, ofWholeApp)
    }
}
