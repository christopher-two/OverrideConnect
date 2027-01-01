/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Show
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

/** A service that only knows what it's given. */
class FakeCatalogRepository(
    consent: Boolean? = true,
    private val results: List<CatalogResult> = emptyList(),
    private val shows: List<Show> = emptyList(),
    private val episodes: Map<Int, List<Episode>> = emptyMap(),
    private val films: List<Film> = emptyList(),
    private val recommendations: List<Film> = emptyList(),
    override val isAvailable: Boolean = true,
) : CatalogRepository {

    val consent = MutableStateFlow(consent)
    val picks = MutableStateFlow<Map<String, MediaPick>>(emptyMap())
    val searched = mutableListOf<String>()
    var isOnline = true

    override fun observeConsent(): Flow<Boolean?> = consent

    override fun setConsent(isAllowed: Boolean) {
        consent.value = isAllowed
    }

    override fun observePick(query: CatalogQuery): Flow<MediaPick?> = picks.map { it[query.key] }

    override fun savePick(queryKey: String, pick: MediaPick) = picks.update { it + (queryKey to pick) }

    override suspend fun search(name: String, isSeries: Boolean?, year: String?): List<CatalogResult>? {
        searched += name
        return results.filter { isSeries == null || it.isSeries == isSeries }.takeIf { isOnline }
    }

    override suspend fun getShow(id: Int): Show? = shows.find { it.id == id }.takeIf { isOnline }

    override suspend fun getEpisodes(showId: Int, season: Int): List<Episode>? = episodes[season].takeIf { isOnline }

    override suspend fun getFilm(id: Int): Film? = films.find { it.id == id }.takeIf { isOnline }

    override suspend fun getRecommendations(filmId: Int): List<Film> = recommendations

    override suspend fun findColor(picture: CatalogPicture): Int = picture.url(WIDTH).hashCode()

    private companion object {
        const val WIDTH = 342
    }
}
