/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

import org.kde.kdeconnect.core.protocol.PluginKeys

/** The settings that are typed, picked elsewhere or chosen from a list. */
enum class TextSetting(override val pluginKey: String) : PluginSetting {
    DrawButtonSide(PluginKeys.DIGITIZER),
    SingleTap(PluginKeys.MOUSEPAD),
    DoubleTap(PluginKeys.MOUSEPAD),
    TripleTap(PluginKeys.MOUSEPAD),
    PointerSensitivity(PluginKeys.MOUSEPAD),
    PointerAcceleration(PluginKeys.MOUSEPAD),
    PlayerStep(PluginKeys.MPRIS),
    MessagesBeforeMms(PluginKeys.SMS),
    BlockedNumbers(PluginKeys.TELEPHONY),
    Ringtone(PluginKeys.FIND_MY_PHONE),
    ShareFolder(PluginKeys.SHARE),
}
