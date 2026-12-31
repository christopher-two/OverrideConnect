/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** A film or series a search came back with. [image] is a path on the picture server. */
data class Found(
    val id: Int,
    val isSeries: Boolean,
    val name: String,
    val originalName: String,
    val year: String?,
    val image: String?,
)

data class Season(val number: Int, val episodes: Int, val airDate: String?)

data class Show(
    val id: Int,
    val name: String,
    val year: String?,
    val genre: String?,
    val image: String?,
    val seasons: List<Season>,
    /** Season and number of the last episode that has been shown, when known. */
    val lastAired: Pair<Int, Int>?,
)

data class Episode(val number: Int, val name: String, val minutes: Int?, val still: String?)

data class Film(
    val id: Int,
    val name: String,
    val year: String?,
    val minutes: Int?,
    val genre: String?,
    val rating: Double?,
    val overview: String,
    val image: String?,
    val backdrop: String?,
)

private const val TIMEOUT_MS = 10_000
private const val MAX_BODY_CHARS = 2_000_000
private const val CACHE_SIZE = 60

/**
 * The parts of The Movie Database (https://www.themoviedb.org) the player needs.
 *
 * Callers must only use this after the user has allowed it: it sends titles to that service.
 * Answers are only kept in memory, well within the six months its terms allow.
 */
class TmdbClient(
    private val key: String,
    private val baseUrl: String,
    private val language: String,
    private val fetch: suspend (url: String, bearer: String?) -> String = ::httpGet,
) {
    private val cache = object : LinkedHashMap<String, JsonObject>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, JsonObject>?) = size > CACHE_SIZE
    }

    /** Films and series called like [query], the best match first. */
    suspend fun search(query: String, series: Boolean? = null, year: String? = null): List<Found> {
        val kind = when (series) {
            true -> "tv"
            false -> "movie"
            null -> "multi"
        }
        val extra = if (year != null && series == false) "&year=$year" else ""
        val reply = get("/search/$kind", "query=${URLEncoder.encode(query, "UTF-8")}$extra")
        return reply.list("results").mapNotNull { result ->
            val isSeries = series ?: when (result.text("media_type")) {
                "tv" -> true
                "movie" -> false
                else -> return@mapNotNull null
            }
            val name = result.text(if (isSeries) "name" else "title") ?: return@mapNotNull null
            Found(
                id = result.number("id") ?: return@mapNotNull null,
                isSeries = isSeries,
                name = name,
                originalName = result.text(if (isSeries) "original_name" else "original_title") ?: name,
                year = result.year(if (isSeries) "first_air_date" else "release_date"),
                image = result.text("poster_path"),
            )
        }
    }

    suspend fun show(id: Int): Show {
        val reply = get("/tv/$id")
        val last = reply["last_episode_to_air"] as? JsonObject
        return Show(
            id = id,
            name = reply.text("name").orEmpty(),
            year = reply.year("first_air_date"),
            genre = reply.list("genres").firstOrNull()?.text("name"),
            image = reply.text("poster_path"),
            seasons = reply.list("seasons").mapNotNull { season ->
                Season(
                    number = season.number("season_number") ?: return@mapNotNull null,
                    episodes = season.number("episode_count") ?: 0,
                    airDate = season.text("air_date"),
                )
            },
            lastAired = last?.let { episode ->
                val season = episode.number("season_number")
                val number = episode.number("episode_number")
                if (season != null && number != null) season to number else null
            },
        )
    }

    suspend fun episodes(show: Int, season: Int): List<Episode> =
        get("/tv/$show/season/$season").list("episodes").mapNotNull { episode ->
            Episode(
                number = episode.number("episode_number") ?: return@mapNotNull null,
                name = episode.text("name").orEmpty(),
                minutes = episode.number("runtime"),
                still = episode.text("still_path"),
            )
        }

    suspend fun film(id: Int): Film = toFilm(get("/movie/$id")) ?: throw IOException("Not a film: $id")

    suspend fun recommendations(id: Int): List<Film> =
        get("/movie/$id/recommendations").list("results").mapNotNull(::toFilm)

    private fun toFilm(reply: JsonObject): Film? = Film(
        id = reply.number("id") ?: return null,
        name = reply.text("title") ?: return null,
        year = reply.year("release_date"),
        minutes = reply.number("runtime")?.takeIf { it > 0 },
        genre = reply.list("genres").firstOrNull()?.text("name"),
        rating = (reply["vote_average"] as? JsonElement)?.takeIf { it != JsonNull }
            ?.jsonPrimitive?.doubleOrNull?.takeIf { it > 0 },
        overview = reply.text("overview").orEmpty(),
        image = reply.text("poster_path"),
        backdrop = reply.text("backdrop_path"),
    )

    private suspend fun get(path: String, query: String = ""): JsonObject {
        // The long read access token goes in a header, the short API key in the address
        val bearer = key.takeIf { it.startsWith("eyJ") }
        val parameters = listOfNotNull(
            query.ifEmpty { null },
            "language=$language",
            if (bearer == null) "api_key=$key" else null,
        ).joinToString("&")
        val url = "$baseUrl$path?$parameters"
        synchronized(cache) { cache[url] }?.let { return it }
        // Also throws IllegalArgumentException when the answer is not the JSON we expect
        val reply = Json.parseToJsonElement(fetch(url, bearer)).jsonObject
        synchronized(cache) { cache[url] = reply }
        return reply
    }
}

private fun JsonObject.text(name: String): String? =
    this[name]?.takeIf { it !is JsonNull }?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

private fun JsonObject.number(name: String): Int? =
    this[name]?.takeIf { it !is JsonNull }?.jsonPrimitive?.intOrNull

private fun JsonObject.year(name: String): String? = text(name)?.take(4)

private fun JsonObject.list(name: String): List<JsonObject> =
    (this[name] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()

private suspend fun httpGet(url: String, bearer: String?): String = withContext(Dispatchers.IO) {
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "catalog-client/1.0")
        if (bearer != null) connection.setRequestProperty("Authorization", "Bearer $bearer")
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) throw IOException("HTTP $code")
        connection.inputStream.bufferedReader().use { reader ->
            val text = StringBuilder()
            val buffer = CharArray(8_192)
            while (true) {
                val read = reader.read(buffer)
                if (read < 0) break
                text.appendRange(buffer, 0, read)
                if (text.length > MAX_BODY_CHARS) throw IOException("Answer too large")
            }
            text.toString()
        }
    } finally {
        connection.disconnect()
    }
}
