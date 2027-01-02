/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

/** @param values null while the plugin isn't there, such as when the device is out of reach */
data class PluginSettings(val pluginName: String, val values: SettingValues?)
