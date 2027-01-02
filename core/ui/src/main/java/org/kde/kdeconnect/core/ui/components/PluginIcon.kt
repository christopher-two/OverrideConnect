/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.components

import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.protocol.PluginKeys

fun pluginIcon(pluginKey: String): ImageVector = when (pluginKey) {
    PluginKeys.MOUSEPAD -> AppIcons.TouchApp
    PluginKeys.MPRIS -> AppIcons.MusicNote
    PluginKeys.RUN_COMMAND -> AppIcons.Terminal
    PluginKeys.PRESENTER -> AppIcons.Slideshow
    PluginKeys.NOTIFICATIONS -> AppIcons.Notifications
    PluginKeys.CLIPBOARD -> AppIcons.ContentPaste
    PluginKeys.SHARE -> AppIcons.Upload
    PluginKeys.CONTACTS -> AppIcons.Contacts
    PluginKeys.FIND_MY_PHONE -> AppIcons.Radar
    PluginKeys.SFTP -> AppIcons.Folder
    PluginKeys.REMOTE_KEYBOARD_IME -> AppIcons.Keyboard
    PluginKeys.BATTERY -> AppIcons.BatteryFull
    PluginKeys.PING -> AppIcons.Lan
    PluginKeys.CONNECTIVITY_REPORT -> AppIcons.SignalCellularAlt
    PluginKeys.FIND_REMOTE_DEVICE -> AppIcons.PhonelinkRing
    PluginKeys.INPUT_DEVICES_RECEIVER -> AppIcons.Devices
    PluginKeys.MOUSE_RECEIVER -> AppIcons.Mouse
    PluginKeys.DIGITIZER -> AppIcons.Draw
    PluginKeys.SMS -> AppIcons.Sms
    PluginKeys.TELEPHONY -> AppIcons.Call
    PluginKeys.MPRIS_RECEIVER -> AppIcons.Headphones
    PluginKeys.REMOTE_KEYBOARD -> AppIcons.KeyboardAlt
    PluginKeys.RECEIVE_NOTIFICATIONS -> AppIcons.NotificationsActive
    else -> AppIcons.Extension
}
