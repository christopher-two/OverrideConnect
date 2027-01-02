/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.NotificationAppsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.PluginSettingsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsViewModel

/** The ViewModels of these screens, which the app creates. */
interface PluginSettingsViewModels {

    @Composable
    fun settings(deviceId: String, pluginKey: String): PluginSettingsViewModel

    @Composable
    fun storageLocations(deviceId: String): StorageLocationsViewModel

    @Composable
    fun notificationApps(): NotificationAppsViewModel
}
