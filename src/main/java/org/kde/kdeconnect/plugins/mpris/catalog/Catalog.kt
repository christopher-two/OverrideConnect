/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import java.text.Normalizer

/** What the player shows about the film or series. */
sealed interface MediaInfo {
    data class Series(
        val show: Show,
        val season: Int,
        val episode: Int,
        val episodes: List<Episode>,
        /** Whether the user said which episode it is, rather than the title. */
        val chosenByHand: Boolean,
    ) : MediaInfo {
        val current: Episode? get() = episodes.firstOrNull { it.number == episode }
        val next: Episode? get() = episodes.firstOrNull { it.number == episode + 1 }
    }

    data class Movie(val film: Film, val recommended: List<Film>, val chosenByHand: Boolean) : MediaInfo
}

/** What the user said is playing. */
data class Pick(val series: Boolean, val id: Int, val season: Int = 0, val episode: Int = 0)

/** Episodes still to watch after [episode]: in its season, and in the whole series. */
fun remainingEpisodes(show: Show, season: Int, episode: Int): Pair<Int, Int> {
    // Only episodes that have been shown count, seasons announced for later don't
    fun aired(of: Season): Int {
        val last = show.lastAired ?: return of.episodes
        return when {
            of.number < last.first -> of.episodes
            of.number == last.first -> last.second
            else -> 0
        }
    }
    val inSeason = show.seasons.firstOrNull { it.number == season }?.let { (aired(it) - episode).coerceAtLeast(0) } ?: 0
    val later = show.seasons.filter { it.number > season }.sumOf { aired(it) }
    return inSeason to inSeason + later
}

/** A name reduced to what matters when comparing two of them. */
internal fun comparable(name: String): String =
    Normalizer.normalize(name.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^\\p{L}\\p{N}]+"), "")

private fun List<Found>.named(name: String): Found? {
    val wanted = comparable(name)
    return firstOrNull { comparable(it.name) == wanted || comparable(it.originalName) == wanted }
}

/** Finds out about what [guess] or [pick] name, or null when nothing fits well enough. */
suspend fun TmdbClient.lookUp(guess: MediaGuess, pick: Pick?): MediaInfo? {
    if (pick != null) {
        return if (pick.series) series(pick.id, pick.season, pick.episode, byHand = true)
        else movie(pick.id, byHand = true)
    }
    return when (guess) {
        is MediaGuess.Episode -> {
            // An episode number says it is a series, so the first answer is a fair one
            val results = search(guess.show, series = true)
            val found = results.named(guess.show) ?: results.firstOrNull() ?: return null
            series(found.id, guess.season, guess.episode, byHand = false)
        }

        is MediaGuess.Film -> {
            val results = search(guess.name, series = false, year = guess.year)
            // With its year the first answer is a fair one, without it only the same name is
            val found = results.named(guess.name) ?: results.firstOrNull().takeIf { guess.year != null } ?: return null
            movie(found.id, byHand = false)
        }

        is MediaGuess.Title -> {
            // A series would still need its episode, which the user has to choose
            val found = search(guess.name).named(guess.name)?.takeIf { !it.isSeries } ?: return null
            movie(found.id, byHand = false)
        }

        is MediaGuess.Unnamed, MediaGuess.Unsure, MediaGuess.Skip -> null
    }
}

private suspend fun TmdbClient.series(id: Int, season: Int, episode: Int, byHand: Boolean): MediaInfo? {
    val show = show(id)
    if (show.seasons.none { it.number == season }) return null
    val episodes = episodes(id, season)
    if (episodes.none { it.number == episode }) return null
    return MediaInfo.Series(show, season, episode, episodes, byHand)
}

private suspend fun TmdbClient.movie(id: Int, byHand: Boolean): MediaInfo {
    val film = film(id)
    // The film is worth showing even when nothing can be recommended
    val recommended = runCatching { recommendations(id) }.getOrDefault(emptyList())
    return MediaInfo.Movie(film, recommended.filter { it.image != null }.take(12), byHand)
}
