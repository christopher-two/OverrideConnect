/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.guess.comparableName
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.MediaGuess
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class FindMediaInfoUseCase(private val catalogRepository: CatalogRepository) {

    /**
     * Null if it isn't known for sure what it is, or the service can't be reached.
     * @param pick what the user said that it is
     */
    suspend operator fun invoke(guess: MediaGuess, pick: MediaPick?): MediaInfo? {
        if (pick != null) {
            return if (pick.isSeries) {
                series(pick.id, pick.season, pick.episode, isChosenByHand = true)
            } else {
                movie(pick.id, isChosenByHand = true)
            }
        }
        return when (guess) {
            is MediaGuess.Episode -> {
                // An episode number says it is a series, so the first answer is a fair one
                val results = catalogRepository.search(guess.show, isSeries = true).orEmpty()
                val found = results.named(guess.show) ?: results.firstOrNull() ?: return null
                series(found.id, guess.season, guess.episode, isChosenByHand = false)
            }
            is MediaGuess.Film -> {
                val results = catalogRepository.search(guess.name, isSeries = false, year = guess.year).orEmpty()
                // With its year the first answer is a fair one, without it only the same name is
                val first = results.firstOrNull().takeIf { guess.year != null }
                val found = results.named(guess.name) ?: first ?: return null
                movie(found.id, isChosenByHand = false)
            }
            is MediaGuess.Title -> {
                // A series would still need its episode, which the user has to choose
                val found = catalogRepository.search(guess.name).orEmpty().named(guess.name)
                found?.takeIf { !it.isSeries }?.let { movie(it.id, isChosenByHand = false) }
            }
            is MediaGuess.Unnamed, MediaGuess.Unsure, MediaGuess.Skip -> null
        }
    }

    private fun List<CatalogResult>.named(name: String): CatalogResult? {
        val wanted = comparableName(name)
        return find { comparableName(it.name) == wanted || comparableName(it.originalName) == wanted }
    }

    private suspend fun series(id: Int, season: Int, episode: Int, isChosenByHand: Boolean): MediaInfo? {
        val show = catalogRepository.getShow(id) ?: return null
        if (show.seasons.none { it.number == season }) return null
        val episodes = catalogRepository.getEpisodes(id, season).orEmpty()
        if (episodes.none { it.number == episode }) return null
        return MediaInfo.Series(show, season, episode, episodes, isChosenByHand)
    }

    private suspend fun movie(id: Int, isChosenByHand: Boolean): MediaInfo? {
        val film = catalogRepository.getFilm(id) ?: return null
        // The film is worth showing even when nothing can be recommended
        val recommended = catalogRepository.getRecommendations(id).orEmpty().filter { it.image != null }
        return MediaInfo.Movie(film, recommended.take(MAX_RECOMMENDED), isChosenByHand)
    }

    private companion object {
        const val MAX_RECOMMENDED = 12
    }
}
