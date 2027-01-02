/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.viewmodels

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import org.kde.kdeconnect.feature.media.presentation.PlayerViewModels
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogViewModel
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyStart
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyViewModel
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsViewModel
import org.kde.kdeconnect.feature.media.presentation.outputs.AudioOutputsViewModel
import org.kde.kdeconnect.feature.media.presentation.player.PlayerViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal object PlayerViewModelsImpl : PlayerViewModels {

    @Composable
    override fun player(deviceId: String, playerName: String): PlayerViewModel =
        koinViewModel { parametersOf(deviceId, playerName) }

    @Composable
    override fun catalog(deviceId: String): CatalogViewModel = koinViewModel { parametersOf(deviceId) }

    @Composable
    override fun lyrics(): LyricsViewModel = koinViewModel()

    @Composable
    override fun identify(start: IdentifyStart, owner: ViewModelStoreOwner): IdentifyViewModel =
        koinViewModel(viewModelStoreOwner = owner) { parametersOf(start) }

    @Composable
    override fun audioOutputs(deviceId: String): AudioOutputsViewModel = koinViewModel { parametersOf(deviceId) }
}
