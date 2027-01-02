/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

/** What is chosen in a plugin. The settings that make no sense for the device or this phone aren't there. */
data class SettingValues(
    val switches: Map<SwitchSetting, Boolean> = emptyMap(),
    val numbers: Map<NumberSetting, Int> = emptyMap(),
    val texts: Map<TextSetting, TextValue> = emptyMap(),
) {
    fun isOn(setting: SwitchSetting): Boolean = switches[setting] == true
}
