/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Show

/** Films and series. Everything that asks the service gives back null if it can't be reached. */
interface CatalogRepository {

    val isAvailable: Boolean

    /** Emits null while the user hasn't answered whether titles may be looked up. */
    fun observeConsent(): Flow<Boolean?>

    fun setConsent(isAllowed: Boolean)

    /** Emits again each time the user picks, even the same thing, as it's the way to try again. */
    fun observePick(query: CatalogQuery): Flow<MediaPick?>

    fun savePick(queryKey: String, pick: MediaPick)

    /**
     * The best match first.
     * @param isSeries null to look for both
     */
    suspend fun search(name: String, isSeries: Boolean? = null, year: String? = null): List<CatalogResult>?

    suspend fun getShow(id: Int): Show?

    suspend fun getEpisodes(showId: Int, season: Int): List<Episode>?

    suspend fun getFilm(id: Int): Film?

    suspend fun getRecommendations(filmId: Int): List<Film>?

    /** The color that stands for a picture, as ARGB. */
    suspend fun findColor(picture: CatalogPicture): Int?
}
