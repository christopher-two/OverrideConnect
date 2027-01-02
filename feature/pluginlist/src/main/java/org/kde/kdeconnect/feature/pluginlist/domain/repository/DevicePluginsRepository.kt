/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.pluginlist.domain.model.DevicePlugins

interface DevicePluginsRepository {

    /** Emits null, and ends, if the device isn't known. */
    fun observePlugins(deviceId: String): Flow<DevicePlugins?>

    fun setPluginEnabled(deviceId: String, pluginKey: String, isEnabled: Boolean)
}
