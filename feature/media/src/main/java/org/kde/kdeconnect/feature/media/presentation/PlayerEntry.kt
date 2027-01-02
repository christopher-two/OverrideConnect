/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.feature.media.presentation.catalog.components.LocalCatalogPictureLoader
import org.kde.kdeconnect.feature.media.presentation.player.PlayerRoot
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.routes.RouteApp

/** @param settings the settings of the player of a device */
fun EntryProviderScope<RouteApp>.playerEntry(
    navigationController: NavigationController,
    metadata: Map<String, Any>,
    viewModels: PlayerViewModels,
    pictureLoader: RemotePictureLoader,
    settings: @Composable (deviceId: String) -> Unit,
) {
    entry<RouteApp.Player>(metadata = metadata) { route ->
        CompositionLocalProvider(LocalCatalogPictureLoader provides pictureLoader) {
            PlayerRoot(
                deviceId = route.deviceId,
                playerName = route.playerName,
                viewModels = viewModels,
                onClose = { navigationController.back() },
                settings = { settings(route.deviceId) },
            )
        }
    }
}
