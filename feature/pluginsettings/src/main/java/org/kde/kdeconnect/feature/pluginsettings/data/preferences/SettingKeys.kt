/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.preferences

import android.content.Context
import android.provider.Settings
import androidx.annotation.StringRes
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.plugins.R as PluginsR
import org.kde.kdeconnect.plugins.mpris.MprisPreferences
import org.kde.kdeconnect.plugins.runcommand.CommandTitlePreference
import org.kde.kdeconnect.plugins.share.ShareDestination
import org.kde.kdeconnect.plugins.telephony.TelephonyPlugin

/** Where each setting is kept. The plugins read the same keys. */
internal class SettingKeys(private val context: Context) {

    fun of(setting: PluginSetting): String = when (setting) {
        is SwitchSetting -> of(setting)
        is NumberSetting -> of(setting)
        is TextSetting -> of(setting)
    }

    /** Whether it's one choice for the whole app rather than for a plugin. */
    fun isOfWholeApp(setting: PluginSetting): Boolean =
        setting.pluginKey == PluginKeys.SHARE ||
            setting == SwitchSetting.Lyrics ||
            setting == SwitchSetting.FilmCatalog

    fun defaultOf(setting: TextSetting): String = when (setting) {
        TextSetting.DrawButtonSide -> context.getString(R.string.digitizer_preference_value_default_draw_button_side)
        TextSetting.SingleTap -> context.getString(PluginsR.string.mousepad_default_single)
        TextSetting.DoubleTap -> context.getString(PluginsR.string.mousepad_default_double)
        TextSetting.TripleTap -> context.getString(PluginsR.string.mousepad_default_triple)
        TextSetting.PointerSensitivity -> context.getString(PluginsR.string.mousepad_default_sensitivity)
        TextSetting.PointerAcceleration -> context.getString(PluginsR.string.mousepad_default_acceleration_profile)
        TextSetting.PlayerStep -> context.getString(PluginsR.string.mpris_time_default)
        TextSetting.MessagesBeforeMms -> context.getString(PluginsR.string.convert_to_mms_after_default)
        TextSetting.Ringtone -> Settings.System.DEFAULT_RINGTONE_URI.toString()
        TextSetting.BlockedNumbers, TextSetting.ShareFolder -> ""
    }

    private fun of(setting: SwitchSetting): String = when (setting) {
        SwitchSetting.Lyrics -> MprisPreferences.LYRICS_ENABLED
        SwitchSetting.FilmCatalog -> MprisPreferences.CATALOG_ENABLED
        SwitchSetting.CustomShareFolder -> ShareDestination.PREFERENCE_CUSTOMIZE_DESTINATION
        SwitchSetting.ShareNotification -> ShareDestination.PREFERENCE_NOTIFICATION
        SwitchSetting.CommandNameAsTitle -> CommandTitlePreference.KEY
        else -> context.getString(resourceOf(setting))
    }

    @StringRes
    private fun resourceOf(setting: SwitchSetting): Int = when (setting) {
        SwitchSetting.SkipSensitiveClipboard -> PluginsR.string.clipboard_preference_key_skip_sensitive
        SwitchSetting.PresenterVolumeKeys -> PluginsR.string.pref_presenter_enable_volume_keys
        SwitchSetting.KeyboardOnlyWhenEditing -> PluginsR.string.remotekeyboard_editing_only
        SwitchSetting.HideDrawButton -> UiR.string.digitizer_preference_key_hide_draw_button
        SwitchSetting.ReverseScroll -> PluginsR.string.mousepad_scroll_direction
        SwitchSetting.GyroscopeMouse -> UiR.string.gyro_mouse_enabled
        SwitchSetting.MouseButtons -> PluginsR.string.mousepad_mouse_buttons_enabled_pref
        SwitchSetting.DoubleTapToDrag -> PluginsR.string.mousepad_doubletap_drag_enabled_pref
        SwitchSetting.ReceiveKeystrokes -> UiR.string.pref_sendkeystrokes_enabled
        SwitchSetting.SendSafeTextAtOnce -> UiR.string.pref_send_safe_text_immediately
        SwitchSetting.ShowKeyboardAtStart -> UiR.string.pref_mousepad_show_keyboard
        SwitchSetting.TvBack -> UiR.string.pref_bigscreen_show_back
        SwitchSetting.TvHome -> UiR.string.pref_bigscreen_show_home
        SwitchSetting.TvClose -> UiR.string.pref_bigscreen_show_close
        SwitchSetting.HideTvTouchpad -> PluginsR.string.pref_bigscreen_hide_mouse_input
        SwitchSetting.PlayerNotification -> PluginsR.string.mpris_notification_key
        SwitchSetting.KeepWatching -> PluginsR.string.mpris_keepwatching_key
        SwitchSetting.PlayerVolumeKeys -> PluginsR.string.pref_mpris_volume_control_key
        SwitchSetting.GroupMessagesAsMms -> PluginsR.string.set_group_message_as_mms
        SwitchSetting.LongTextAsMms -> PluginsR.string.set_long_text_as_mms
        SwitchSetting.NotificationsOnlyWhileScreenOff -> PluginsR.string.pref_notification_screen_off_key
        SwitchSetting.FlashWhenRinging -> PluginsR.string.findmyphone_preference_key_flashlight
        SwitchSetting.Lyrics,
        SwitchSetting.FilmCatalog,
        SwitchSetting.CustomShareFolder,
        SwitchSetting.ShareNotification,
        SwitchSetting.CommandNameAsTitle,
        -> error("The key of $setting isn't a resource")
    }

    private fun of(setting: NumberSetting): String = when (setting) {
        NumberSetting.PresenterSensitivity -> context.getString(PluginsR.string.pref_presenter_sensitivity)
        NumberSetting.ScrollSensitivity -> context.getString(PluginsR.string.mousepad_scroll_sensitivity)
        NumberSetting.GyroscopeSensitivity -> context.getString(UiR.string.gyro_mouse_sensitivity)
    }

    private fun of(setting: TextSetting): String = when (setting) {
        TextSetting.DrawButtonSide -> context.getString(UiR.string.digitizer_preference_key_draw_button_side)
        TextSetting.SingleTap -> context.getString(PluginsR.string.mousepad_single_tap_key)
        TextSetting.DoubleTap -> context.getString(PluginsR.string.mousepad_double_tap_key)
        TextSetting.TripleTap -> context.getString(PluginsR.string.mousepad_triple_tap_key)
        TextSetting.PointerSensitivity -> context.getString(PluginsR.string.mousepad_sensitivity_key)
        TextSetting.PointerAcceleration -> context.getString(PluginsR.string.mousepad_acceleration_profile_key)
        TextSetting.PlayerStep -> context.getString(PluginsR.string.mpris_time_key)
        TextSetting.MessagesBeforeMms -> context.getString(PluginsR.string.convert_to_mms_after)
        TextSetting.BlockedNumbers -> TelephonyPlugin.KEY_PREF_BLOCKED_NUMBERS
        TextSetting.Ringtone -> context.getString(PluginsR.string.findmyphone_preference_key_ringtone)
        TextSetting.ShareFolder -> ShareDestination.PREFERENCE_DESTINATION
    }
}
