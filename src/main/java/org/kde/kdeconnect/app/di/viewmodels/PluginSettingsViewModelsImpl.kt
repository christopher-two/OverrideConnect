/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.viewmodels

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.pluginsettings.presentation.PluginSettingsViewModels
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.NotificationAppsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.PluginSettingsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal object PluginSettingsViewModelsImpl : PluginSettingsViewModels {

    @Composable
    override fun settings(deviceId: String, pluginKey: String): PluginSettingsViewModel =
        koinViewModel { parametersOf(deviceId, pluginKey) }

    @Composable
    override fun storageLocations(deviceId: String): StorageLocationsViewModel =
        koinViewModel { parametersOf(deviceId) }

    @Composable
    override fun notificationApps(): NotificationAppsViewModel = koinViewModel()
}
