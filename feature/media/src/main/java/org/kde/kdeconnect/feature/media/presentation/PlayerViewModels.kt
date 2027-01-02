/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogViewModel
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyStart
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyViewModel
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsViewModel
import org.kde.kdeconnect.feature.media.presentation.outputs.AudioOutputsViewModel
import org.kde.kdeconnect.feature.media.presentation.player.PlayerViewModel

/** The ViewModels of the player and what opens over it, which the app creates. */
interface PlayerViewModels {

    @Composable
    fun player(deviceId: String, playerName: String): PlayerViewModel

    @Composable
    fun catalog(deviceId: String): CatalogViewModel

    @Composable
    fun lyrics(): LyricsViewModel

    @Composable
    fun identify(start: IdentifyStart, owner: ViewModelStoreOwner): IdentifyViewModel

    @Composable
    fun audioOutputs(deviceId: String): AudioOutputsViewModel
}
