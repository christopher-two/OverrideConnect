/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

import org.kde.kdeconnect.core.protocol.PluginKeys

/** The settings that go from 0 to 100. */
enum class NumberSetting(override val pluginKey: String, val default: Int) : PluginSetting {
    PresenterSensitivity(PluginKeys.PRESENTER, default = 50),
    ScrollSensitivity(PluginKeys.MOUSEPAD, default = 100),
    GyroscopeSensitivity(PluginKeys.MOUSEPAD, default = 100),
}
