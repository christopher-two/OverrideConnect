/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange

sealed interface PluginSettingsAction {
    data class Change(val change: SettingChange) : PluginSettingsAction
    data object ShowStats : PluginSettingsAction
    data object HideStats : PluginSettingsAction
}
