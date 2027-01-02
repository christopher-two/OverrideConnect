/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.model

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.presentation.touchpad.touchpadSettingGroups

class SettingGroupsTest {

    private val pluginKeys = listOf(
        PluginKeys.CLIPBOARD, PluginKeys.PRESENTER, PluginKeys.REMOTE_KEYBOARD_IME, PluginKeys.DIGITIZER,
        PluginKeys.MPRIS, PluginKeys.RUN_COMMAND, PluginKeys.SMS, PluginKeys.TELEPHONY, PluginKeys.NOTIFICATIONS,
    )

    private fun settingsOf(groups: List<SettingGroup>): List<PluginSetting> = groups.flatMap { it.rows }.map { row ->
        when (row) {
            is SettingRow.Switch -> row.setting
            is SettingRow.Slider -> row.setting
            is SettingRow.Choice -> row.setting
            is SettingRow.Typed -> row.setting
        }
    }

    @Test
    fun everySettingOfThePluginsThatOnlyHaveRowsIsShownOnce() {
        val all: List<PluginSetting> = SwitchSetting.entries + NumberSetting.entries + TextSetting.entries
        pluginKeys.forEach { key ->
            assertEquals(
                key,
                all.filter { it.pluginKey == key }.sortedBy { it.toString() },
                settingsOf(settingGroupsOf(key)).sortedBy { it.toString() },
            )
        }
    }

    @Test
    fun everySwitchOfTheTouchpadIsShownOnce() = assertEquals(
        SwitchSetting.entries.filter { it.pluginKey == PluginKeys.MOUSEPAD }.sorted(),
        settingsOf(touchpadSettingGroups).filterIsInstance<SwitchSetting>().sorted(),
    )
}
