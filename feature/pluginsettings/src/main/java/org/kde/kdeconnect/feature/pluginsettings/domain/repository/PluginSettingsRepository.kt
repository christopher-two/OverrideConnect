/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange

interface PluginSettingsRepository {

    /** Emits null if the device isn't known. */
    fun observe(deviceId: String, pluginKey: String): Flow<PluginSettings?>

    fun change(deviceId: String, change: SettingChange)
}
