/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.core.picture.SeedColorFinder
import org.kde.kdeconnect.feature.media.data.remote.TmdbClient
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Show
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.plugins.mpris.MprisPreferences

class CatalogRepositoryImpl(
    private val context: Context,
    private val client: TmdbClient,
    private val pictureLoader: RemotePictureLoader,
    private val seedColorFinder: SeedColorFinder,
    override val isAvailable: Boolean,
) : CatalogRepository {

    private val preferences: SharedPreferences
        get() = DefaultPreferences.get(context)

    private val picks: SharedPreferences by lazy {
        context.getSharedPreferences("mpris_catalog_picks", Context.MODE_PRIVATE)
    }

    override fun observeConsent(): Flow<Boolean?> = preferences.observeKeys(setOf(MprisPreferences.CATALOG_ENABLED))
        .map {
            if (preferences.contains(MprisPreferences.CATALOG_ENABLED)) {
                preferences.getBoolean(MprisPreferences.CATALOG_ENABLED, false)
            } else {
                null
            }
        }

    override fun setConsent(isAllowed: Boolean) =
        preferences.edit { putBoolean(MprisPreferences.CATALOG_ENABLED, isAllowed) }

    override fun observePick(query: CatalogQuery): Flow<MediaPick?> =
        picks.observeKeys(setOf(query.key)).map { readPick(query.key) }

    private fun readPick(key: String): MediaPick? {
        val parts = picks.getString(key, null)?.split(':')?.takeIf { it.size == PICK_PARTS } ?: return null
        val savedAt = parts[4].toLongOrNull() ?: return null
        if (System.currentTimeMillis() - savedAt > PICK_LIFETIME_MS) return null
        return MediaPick(
            isSeries = parts[0] == KIND_SERIES,
            id = parts[1].toIntOrNull() ?: return null,
            season = parts[2].toIntOrNull() ?: 0,
            episode = parts[3].toIntOrNull() ?: 0,
        )
    }

    override fun savePick(queryKey: String, pick: MediaPick) {
        val kind = if (pick.isSeries) KIND_SERIES else KIND_FILM
        picks.edit {
            putString(queryKey, "$kind:${pick.id}:${pick.season}:${pick.episode}:${System.currentTimeMillis()}")
        }
    }

    override suspend fun search(name: String, isSeries: Boolean?, year: String?): List<CatalogResult>? =
        ask { client.search(name, isSeries, year) }

    override suspend fun getShow(id: Int): Show? = ask { client.getShow(id) }

    override suspend fun getEpisodes(showId: Int, season: Int): List<Episode>? =
        ask { client.getEpisodes(showId, season) }

    override suspend fun getFilm(id: Int): Film? = ask { client.getFilm(id) }

    override suspend fun getRecommendations(filmId: Int): List<Film>? = ask { client.getRecommendations(filmId) }

    override suspend fun findColor(picture: CatalogPicture): Int? {
        val url = picture.url(COLOR_WIDTH)
        seedColorFinder.peek(url)?.let { return it }
        return pictureLoader.load(url)?.let { seedColorFinder.find(url, it) }
    }

    private suspend fun <T> ask(question: suspend () -> T): T? = try {
        question()
    } catch (e: IOException) {
        Log.w(TAG, "Could not reach the film service", e)
        null
    } catch (e: IllegalArgumentException) {
        // Also covers answers that are not the JSON we expect
        Log.w(TAG, "Unexpected answer from the film service", e)
        null
    }

    private companion object {
        const val TAG = "CatalogRepository"
        const val KIND_SERIES = "tv"
        const val KIND_FILM = "movie"
        const val PICK_PARTS = 5
        const val PICK_LIFETIME_MS = 180L * 24 * 60 * 60 * 1000
        const val COLOR_WIDTH = 342
    }
}
