/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.remote

import java.io.IOException
import java.net.URLEncoder
import kotlin.math.abs
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.kde.kdeconnect.core.network.HttpClient
import org.kde.kdeconnect.core.network.HttpReply
import org.kde.kdeconnect.feature.media.domain.lyrics.LrcParser
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.SongKey

/** LRCLIB (https://lrclib.net), a free community database of lyrics. */
class LrcLibClient(private val httpClient: HttpClient) {

    /**
     * @throws IOException if it can't be reached
     * @throws IllegalArgumentException if it answers something else than expected
     */
    suspend fun findLyrics(song: SongKey): Lyrics = findExact(song) ?: search(song)

    /** It needs every field. Players that don't report them go straight to the search. */
    private suspend fun findExact(song: SongKey): Lyrics? {
        if (song.album.isEmpty() || song.durationSec <= 0) return null
        val reply = get(
            "$BASE_URL/get?track_name=${encode(song.title)}&artist_name=${encode(song.artist)}" +
                "&album_name=${encode(song.album)}&duration=${song.durationSec}"
        )
        return when {
            reply.isOk -> toLyrics(Json.parseToJsonElement(reply.body))
            reply.isNotFound -> null
            else -> throw IOException("HTTP ${reply.code}")
        }
    }

    private suspend fun search(song: SongKey): Lyrics {
        val reply = get("$BASE_URL/search?track_name=${encode(song.title)}&artist_name=${encode(song.artist)}")
        if (!reply.isOk) throw IOException("HTTP ${reply.code}")
        val found = Json.parseToJsonElement(reply.body).jsonArray
            .filter { lastsAbout(it, song.durationSec) }
            .mapNotNull(::toLyrics)
        return found.find { it is Lyrics.Synced } ?: found.firstOrNull() ?: Lyrics.NotFound
    }

    private fun lastsAbout(record: JsonElement, seconds: Long): Boolean {
        val duration = record.jsonObject["duration"]?.jsonPrimitive?.doubleOrNull
        return seconds <= 0 || (duration != null && abs(duration - seconds) <= DURATION_TOLERANCE_SEC)
    }

    private fun toLyrics(record: JsonElement): Lyrics? {
        val fields = record.jsonObject
        fun text(name: String) = fields[name]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        val synced = text("syncedLyrics")?.let(LrcParser::parse)
        if (!synced.isNullOrEmpty()) return Lyrics.Synced(synced)
        text("plainLyrics")?.let { return Lyrics.Plain(it.trim().lines()) }
        return if (fields["instrumental"]?.jsonPrimitive?.booleanOrNull == true) Lyrics.Instrumental else null
    }

    private suspend fun get(url: String): HttpReply =
        httpClient.get(url, mapOf("User-Agent" to "lyrics-client/1.0"))

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val BASE_URL = "https://lrclib.net/api"

        /** A search result is only trusted when it lasts about as long as the song that is playing. */
        const val DURATION_TOLERANCE_SEC = 3.0
    }
}
