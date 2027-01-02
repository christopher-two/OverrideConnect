/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

import org.kde.kdeconnect.core.protocol.PluginKeys

/** The settings that are on or off. */
enum class SwitchSetting(override val pluginKey: String, val default: Boolean) : PluginSetting {
    SkipSensitiveClipboard(PluginKeys.CLIPBOARD, default = false),
    PresenterVolumeKeys(PluginKeys.PRESENTER, default = true),
    KeyboardOnlyWhenEditing(PluginKeys.REMOTE_KEYBOARD_IME, default = true),
    HideDrawButton(PluginKeys.DIGITIZER, default = false),

    ReverseScroll(PluginKeys.MOUSEPAD, default = false),
    GyroscopeMouse(PluginKeys.MOUSEPAD, default = false),
    MouseButtons(PluginKeys.MOUSEPAD, default = true),
    DoubleTapToDrag(PluginKeys.MOUSEPAD, default = true),
    ReceiveKeystrokes(PluginKeys.MOUSEPAD, default = true),
    SendSafeTextAtOnce(PluginKeys.MOUSEPAD, default = true),
    ShowKeyboardAtStart(PluginKeys.MOUSEPAD, default = false),
    TvBack(PluginKeys.MOUSEPAD, default = true),
    TvHome(PluginKeys.MOUSEPAD, default = true),
    TvClose(PluginKeys.MOUSEPAD, default = true),
    HideTvTouchpad(PluginKeys.MOUSEPAD, default = false),

    PlayerNotification(PluginKeys.MPRIS, default = true),
    KeepWatching(PluginKeys.MPRIS, default = true),
    PlayerVolumeKeys(PluginKeys.MPRIS, default = true),
    Lyrics(PluginKeys.MPRIS, default = false),
    FilmCatalog(PluginKeys.MPRIS, default = false),

    CommandNameAsTitle(PluginKeys.RUN_COMMAND, default = true),

    GroupMessagesAsMms(PluginKeys.SMS, default = true),
    LongTextAsMms(PluginKeys.SMS, default = false),

    NotificationsOnlyWhileScreenOff(PluginKeys.NOTIFICATIONS, default = false),

    FlashWhenRinging(PluginKeys.FIND_MY_PHONE, default = false),

    CustomShareFolder(PluginKeys.SHARE, default = false),
    ShareNotification(PluginKeys.SHARE, default = true),
}
