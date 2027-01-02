/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media

import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.model.Show

/** A remote with what the tests care about. */
fun testRemote(vararg players: Player, isReachable: Boolean = true) = MediaRemote(
    device = DeviceStatus("Laptop", isReachable),
    players = players.toList(),
    mainPlayerName = (players.find { it.isPlaying } ?: players.firstOrNull())?.name,
    stepMs = 10_000,
    hasOutputs = true,
    canType = true,
    canOpenPages = true,
)

fun testFilm(id: Int, name: String, image: CatalogPicture? = null) =
    Film(id, name, "2024", minutes = 100, genre = "Drama", rating = 7.5, overview = "", image = image, backdrop = null)

fun testShow(vararg seasons: Season, lastAired: Pair<Int, Int>? = null) =
    Show(id = 7, name = "Faro Norte", year = "2025", genre = "Drama", image = null, seasons.toList(), lastAired)
