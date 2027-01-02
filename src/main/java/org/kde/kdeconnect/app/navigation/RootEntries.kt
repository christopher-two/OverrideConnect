/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.navigation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.app.di.viewmodels.PlayerViewModelsImpl
import org.kde.kdeconnect.app.di.viewmodels.PluginSettingsViewModelsImpl
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.about.presentation.easteregg.easterEggEntry
import org.kde.kdeconnect.feature.media.presentation.playerEntry
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteApp
import org.kde.kdeconnect.feature.navigation.wrappers.playerTransitions
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.PluginSettingsPanel

/** The routes that take the whole screen. */
internal fun EntryProviderScope<RouteApp>.rootEntries(
    navigationController: NavigationController,
    pictureLoader: RemotePictureLoader,
) {
    playerEntry(
        navigationController = navigationController,
        metadata = playerTransitions,
        viewModels = PlayerViewModelsImpl,
        pictureLoader = pictureLoader,
        settings = { deviceId ->
            PluginSettingsPanel(
                viewModel = PluginSettingsViewModelsImpl.settings(deviceId, PluginKeys.MPRIS),
                pluginKey = PluginKeys.MPRIS,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
    easterEggEntry()
}
