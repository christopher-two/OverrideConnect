/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

data class Show(
    val id: Int,
    val name: String,
    val year: String?,
    val genre: String?,
    val image: CatalogPicture?,
    val seasons: List<Season>,
    /** Season and number of the last episode that has been shown, when known. */
    val lastAired: Pair<Int, Int>?,
) {
    /** Episodes still to watch after [episode]: in its [season], and in the whole series. */
    fun remainingEpisodes(season: Int, episode: Int): Pair<Int, Int> {
        val current = seasons.find { it.number == season }
        val inSeason = if (current == null) 0 else (airedEpisodes(current) - episode).coerceAtLeast(0)
        return inSeason to inSeason + seasons.filter { it.number > season }.sumOf(::airedEpisodes)
    }

    /** Only episodes that have been shown count, seasons announced for later don't. */
    private fun airedEpisodes(season: Season): Int {
        val (lastSeason, lastEpisode) = lastAired ?: return season.episodeCount
        return when {
            season.number < lastSeason -> season.episodeCount
            season.number == lastSeason -> lastEpisode
            else -> 0
        }
    }
}
