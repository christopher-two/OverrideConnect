/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.model

import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting

/** The rows of the plugins that have nothing else in their settings, or that have them next to something else. */
internal fun settingGroupsOf(pluginKey: String): List<SettingGroup> = when (pluginKey) {
    PluginKeys.CLIPBOARD -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.SkipSensitiveClipboard,
                    titleRes = R.string.clipboard_preference_title_skip_sensitive,
                    summaryRes = R.string.clipboard_preference_summary_skip_sensitive,
                ),
            )
        )
    )
    PluginKeys.PRESENTER -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.PresenterVolumeKeys,
                    titleRes = R.string.pref_presenter_enable_volume_keys_title,
                    summaryRes = R.string.pref_presenter_enable_volume_keys_summary,
                ),
                SettingRow.Slider(NumberSetting.PresenterSensitivity, R.string.pref_presenter_sensitivity_title),
            )
        )
    )
    PluginKeys.REMOTE_KEYBOARD_IME -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.KeyboardOnlyWhenEditing,
                    titleRes = R.string.remotekeyboard_editing_only_title,
                ),
            )
        )
    )
    PluginKeys.DIGITIZER -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.HideDrawButton,
                    titleRes = R.string.digitizer_preference_title_hide_draw_button,
                    summaryRes = R.string.digitizer_preference_summary_hide_draw_button,
                ),
                SettingRow.Choice(
                    setting = TextSetting.DrawButtonSide,
                    titleRes = R.string.digitizer_preference_title_draw_button_side,
                    entriesRes = R.array.digitizer_preference_entries_draw_button_side,
                    valuesRes = R.array.digitizer_preference_values_draw_button_side,
                ),
            )
        )
    )
    PluginKeys.MPRIS -> listOf(playerSettings)
    PluginKeys.RUN_COMMAND -> listOf(
        SettingGroup(
            rows = listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.CommandNameAsTitle,
                    titleRes = R.string.runcommand_name_as_title_title,
                    summaryRes = R.string.runcommand_name_as_title_summary_on,
                    summaryWhenOffRes = R.string.runcommand_name_as_title_summary_off,
                ),
            ),
            titleRes = R.string.runcommand_category_device_controls_title,
            summaryRes = R.string.runcommand_device_controls_summary,
        )
    )
    PluginKeys.SMS -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(SwitchSetting.GroupMessagesAsMms, R.string.set_group_message_as_mms_title),
                SettingRow.Switch(SwitchSetting.LongTextAsMms, R.string.set_long_text_as_mms_title),
                SettingRow.Choice(
                    setting = TextSetting.MessagesBeforeMms,
                    titleRes = R.string.convert_to_mms_after_title,
                    entriesRes = R.array.convert_to_mms_after_entries,
                    valuesRes = R.array.convert_to_mms_after_values,
                ),
            )
        )
    )
    PluginKeys.TELEPHONY -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Typed(
                    setting = TextSetting.BlockedNumbers,
                    titleRes = R.string.telephony_pref_blocked_title,
                    messageRes = R.string.telephony_pref_blocked_dialog_desc,
                ),
            )
        )
    )
    PluginKeys.NOTIFICATIONS -> listOf(
        SettingGroup(
            listOf(
                SettingRow.Switch(
                    setting = SwitchSetting.NotificationsOnlyWhileScreenOff,
                    titleRes = R.string.notifications_only_screen_off,
                ),
            )
        )
    )
    else -> emptyList()
}

private val playerSettings = SettingGroup(
    listOf(
        SettingRow.Choice(
            setting = TextSetting.PlayerStep,
            titleRes = R.string.mpris_time_settings_title,
            entriesRes = R.array.mpris_time_entries,
            valuesRes = R.array.mpris_time_entries_values,
            summaryRes = R.string.mpris_time_settings_summary,
        ),
        SettingRow.Switch(
            setting = SwitchSetting.PlayerNotification,
            titleRes = R.string.mpris_notification_settings_title,
            summaryRes = R.string.mpris_notification_settings_summary,
        ),
        SettingRow.Switch(
            setting = SwitchSetting.KeepWatching,
            titleRes = R.string.mpris_keepwatching_settings_title,
            summaryRes = R.string.mpris_keepwatching_settings_summary,
        ),
        SettingRow.Switch(
            setting = SwitchSetting.PlayerVolumeKeys,
            titleRes = R.string.pref_mpris_volume_control_title,
            summaryRes = R.string.pref_mpris_volume_control_summary,
        ),
        SettingRow.Switch(
            setting = SwitchSetting.Lyrics,
            titleRes = R.string.mpris_lyrics_settings_title,
            summaryRes = R.string.mpris_lyrics_settings_summary,
        ),
        SettingRow.Switch(
            setting = SwitchSetting.FilmCatalog,
            titleRes = R.string.mpris_catalog_settings_title,
            summaryRes = R.string.mpris_catalog_settings_summary,
        ),
    )
)
