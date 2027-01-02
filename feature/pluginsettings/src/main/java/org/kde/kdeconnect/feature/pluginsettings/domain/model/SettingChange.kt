/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

sealed interface SettingChange {
    val setting: PluginSetting

    data class Switch(override val setting: SwitchSetting, val isOn: Boolean) : SettingChange
    data class Number(override val setting: NumberSetting, val value: Int) : SettingChange
    data class Text(override val setting: TextSetting, val value: String) : SettingChange
}
