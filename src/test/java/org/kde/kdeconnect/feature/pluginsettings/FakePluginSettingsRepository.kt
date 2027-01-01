/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.PluginSettingsRepository

class FakePluginSettingsRepository(settings: PluginSettings?) : PluginSettingsRepository {

    val settings = MutableStateFlow(settings)
    val changes = mutableListOf<SettingChange>()

    override fun observe(deviceId: String, pluginKey: String): Flow<PluginSettings?> = settings

    override fun change(deviceId: String, change: SettingChange) {
        changes += change
    }
}
