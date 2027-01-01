/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.remote

import androidx.collection.LruCache
import java.io.IOException
import java.net.URLEncoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.kde.kdeconnect.core.network.HttpClient
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.model.Show

/**
 * The film service. Everything throws [IOException] if it can't be reached, and [IllegalArgumentException] if it
 * answers something else than expected.
 */
class TmdbClient(
    private val config: TmdbConfig,
    private val httpClient: HttpClient,
) {
    private val cache = LruCache<String, JsonObject>(MAX_CACHED)

    /**
     * The best match first.
     * @param isSeries null to look for both
     */
    suspend fun search(query: String, isSeries: Boolean?, year: String?): List<CatalogResult> {
        val kind = when (isSeries) {
            true -> "tv"
            false -> "movie"
            null -> "multi"
        }
        val extra = if (year != null && isSeries == false) "&year=$year" else ""
        val reply = get("/search/$kind", "query=${URLEncoder.encode(query, "UTF-8")}$extra")
        return reply.list("results").mapNotNull { toResult(it, isSeries) }
    }

    private fun toResult(reply: JsonObject, isSeries: Boolean?): CatalogResult? {
        val isShow = isSeries ?: when (reply.text("media_type")) {
            "tv" -> true
            "movie" -> false
            else -> return null
        }
        val name = reply.text(if (isShow) "name" else "title") ?: return null
        return CatalogResult(
            id = reply.number("id") ?: return null,
            isSeries = isShow,
            name = name,
            originalName = reply.text(if (isShow) "original_name" else "original_title") ?: name,
            year = reply.year(if (isShow) "first_air_date" else "release_date"),
            image = reply.picture("poster_path"),
        )
    }

    suspend fun getShow(id: Int): Show {
        val reply = get("/tv/$id")
        val last = reply["last_episode_to_air"] as? JsonObject
        val lastSeason = last?.number("season_number")
        val lastEpisode = last?.number("episode_number")
        return Show(
            id = id,
            name = reply.text("name").orEmpty(),
            year = reply.year("first_air_date"),
            genre = reply.list("genres").firstOrNull()?.text("name"),
            image = reply.picture("poster_path"),
            seasons = reply.list("seasons").mapNotNull { season ->
                season.number("season_number")?.let { Season(it, season.number("episode_count") ?: 0) }
            },
            lastAired = if (lastSeason != null && lastEpisode != null) lastSeason to lastEpisode else null,
        )
    }

    suspend fun getEpisodes(showId: Int, season: Int): List<Episode> =
        get("/tv/$showId/season/$season").list("episodes").mapNotNull { episode ->
            Episode(
                number = episode.number("episode_number") ?: return@mapNotNull null,
                name = episode.text("name").orEmpty(),
                minutes = episode.number("runtime"),
                still = episode.picture("still_path"),
            )
        }

    suspend fun getFilm(id: Int): Film = toFilm(get("/movie/$id")) ?: throw IOException("Not a film: $id")

    suspend fun getRecommendations(filmId: Int): List<Film> =
        get("/movie/$filmId/recommendations").list("results").mapNotNull(::toFilm)

    private fun toFilm(reply: JsonObject): Film? = Film(
        id = reply.number("id") ?: return null,
        name = reply.text("title") ?: return null,
        year = reply.year("release_date"),
        minutes = reply.number("runtime")?.takeIf { it > 0 },
        genre = reply.list("genres").firstOrNull()?.text("name"),
        rating = reply.primitive("vote_average")?.doubleOrNull?.takeIf { it > 0 },
        overview = reply.text("overview").orEmpty(),
        image = reply.picture("poster_path"),
        backdrop = reply.picture("backdrop_path"),
    )

    private suspend fun get(path: String, query: String = ""): JsonObject {
        // The long read access token goes in a header, the short API key in the address
        val isToken = config.key.startsWith("eyJ")
        val parameters = listOfNotNull(
            query.ifEmpty { null },
            "language=${config.language}",
            if (isToken) null else "api_key=${config.key}",
        ).joinToString("&")
        val url = "${config.baseUrl}$path?$parameters"
        cache[url]?.let { return it }

        val headers = mapOf("Accept" to "application/json", "User-Agent" to "catalog-client/1.0")
        val reply = httpClient.get(url, if (isToken) headers + ("Authorization" to "Bearer ${config.key}") else headers)
        if (!reply.isOk) throw IOException("HTTP ${reply.code}")
        return Json.parseToJsonElement(reply.body).jsonObject.also { cache.put(url, it) }
    }

    private fun JsonObject.primitive(name: String): JsonPrimitive? =
        this[name]?.takeIf { it !is JsonNull }?.jsonPrimitive

    private fun JsonObject.text(name: String): String? = primitive(name)?.contentOrNull?.takeIf { it.isNotBlank() }

    private fun JsonObject.number(name: String): Int? = primitive(name)?.intOrNull

    private fun JsonObject.year(name: String): String? = text(name)?.take(YEAR_DIGITS)

    private fun JsonObject.picture(name: String): CatalogPicture? =
        text(name)?.let { CatalogPicture(config.imageUrl, it) }

    private fun JsonObject.list(name: String): List<JsonObject> =
        (this[name] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()

    private companion object {
        const val MAX_CACHED = 60
        const val YEAR_DIGITS = 4
    }
}
