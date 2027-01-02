/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.touchpad

import org.kde.kdeconnect.feature.navigation.R as NavigationR
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingGroup
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingRow

internal val touchpadSettingGroups = listOf(
    SettingGroup(
        rows = listOf(
            SettingRow.Switch(SwitchSetting.ReverseScroll, R.string.mousepad_scroll_direction_title),
            SettingRow.Switch(
                setting = SwitchSetting.GyroscopeMouse,
                titleRes = R.string.gyro_mouse_enabled_title,
                summaryRes = R.string.gyro_mouse_enabled_summary,
            ),
            SettingRow.Switch(SwitchSetting.MouseButtons, R.string.mousepad_mouse_buttons_title),
        ),
        titleRes = R.string.mousepad_more_section,
    ),
    SettingGroup(
        listOf(
            SettingRow.Switch(
                setting = SwitchSetting.DoubleTapToDrag,
                titleRes = R.string.mousepad_drag_title,
                summaryRes = R.string.double_tap_to_drag,
                summaryWhenOffRes = R.string.hold_to_drag,
            ),
            SettingRow.Slider(NumberSetting.GyroscopeSensitivity, R.string.gyro_mouse_sensitivity_title),
        )
    ),
    SettingGroup(
        rows = listOf(
            SettingRow.Switch(
                setting = SwitchSetting.ReceiveKeystrokes,
                titleRes = R.string.sendkeystrokes_pref_enabled,
                summaryRes = R.string.sendkeystrokes_pref_enabled_summary,
            ),
            SettingRow.Switch(
                setting = SwitchSetting.SendSafeTextAtOnce,
                titleRes = R.string.sendkeystrokes_safe_text_enabled,
                summaryRes = R.string.sendkeystrokes_safe_text_enabled_summary,
            ),
            SettingRow.Switch(SwitchSetting.ShowKeyboardAtStart, R.string.mousepad_show_keyboard),
        ),
        titleRes = R.string.sendkeystrokes_pref_category_title,
        summaryRes = R.string.sendkeystrokes_pref_category_summary,
    ),
    SettingGroup(
        rows = listOf(
            SettingRow.Switch(SwitchSetting.TvBack, R.string.bigscreen_show_back_title),
            SettingRow.Switch(SwitchSetting.TvHome, R.string.bigscreen_show_home_title),
            SettingRow.Switch(SwitchSetting.TvClose, R.string.bigscreen_show_close_title),
            SettingRow.Switch(SwitchSetting.HideTvTouchpad, R.string.bigscreen_hide_mouse_input),
        ),
        titleRes = NavigationR.string.pref_plugin_bigscreen,
    ),
)
