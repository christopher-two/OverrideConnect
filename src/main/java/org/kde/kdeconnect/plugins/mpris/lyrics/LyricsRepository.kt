/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.lyrics

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.abs

/** What identifies a song when asking for its lyrics. */
data class SongKey(val title: String, val artist: String, val album: String, val durationSec: Long)

data class HttpReply(val code: Int, val body: String)

private const val BASE_URL = "https://lrclib.net/api"
private const val TIMEOUT_MS = 10_000
private const val MAX_BODY_CHARS = 1_000_000
private const val CACHE_SIZE = 40

/** A search result is only trusted when it lasts about as long as the song that is playing. */
private const val DURATION_TOLERANCE_SEC = 3.0

/**
 * Looks lyrics up on LRCLIB (https://lrclib.net), a free community database.
 *
 * Callers must only use this after the user has turned lyrics on: it sends the song's title, artist,
 * album and duration to that service.
 */
class LyricsRepository(private val fetch: suspend (String) -> HttpReply = ::httpsGet) {
    private val cache = object : LinkedHashMap<SongKey, Lyrics>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SongKey, Lyrics>?) = size > CACHE_SIZE
    }

    suspend fun lyrics(song: SongKey): Lyrics {
        synchronized(cache) { cache[song] }?.let { return it }
        val result = try {
            lookUp(song)
        } catch (e: IOException) {
            Log.w("LyricsRepository", "Could not reach the lyrics service", e)
            Lyrics.Failed
        } catch (e: IllegalArgumentException) {
            // Also covers answers that are not the JSON we expect
            Log.w("LyricsRepository", "Unexpected answer from the lyrics service", e)
            Lyrics.Failed
        }
        if (result != Lyrics.Failed) synchronized(cache) { cache[song] = result }
        return result
    }

    private suspend fun lookUp(song: SongKey): Lyrics {
        // The exact match needs every field; players that don't report them go straight to the search
        if (song.album.isNotEmpty() && song.durationSec > 0) {
            val reply = fetch(
                "$BASE_URL/get?track_name=${encode(song.title)}&artist_name=${encode(song.artist)}" +
                    "&album_name=${encode(song.album)}&duration=${song.durationSec}"
            )
            if (reply.code == HttpURLConnection.HTTP_OK) {
                toLyrics(Json.parseToJsonElement(reply.body))?.let { return it }
            } else if (reply.code != HttpURLConnection.HTTP_NOT_FOUND) {
                throw IOException("HTTP ${reply.code}")
            }
        }
        val reply = fetch("$BASE_URL/search?track_name=${encode(song.title)}&artist_name=${encode(song.artist)}")
        if (reply.code != HttpURLConnection.HTTP_OK) throw IOException("HTTP ${reply.code}")
        val candidates = Json.parseToJsonElement(reply.body).jsonArray.filter { candidate ->
            val duration = candidate.jsonObject["duration"]?.jsonPrimitive?.doubleOrNull
            song.durationSec <= 0 || (duration != null && abs(duration - song.durationSec) <= DURATION_TOLERANCE_SEC)
        }
        val found = candidates.mapNotNull(::toLyrics)
        return found.firstOrNull { it is Lyrics.Synced } ?: found.firstOrNull() ?: Lyrics.NotFound
    }

    private fun toLyrics(record: JsonElement): Lyrics? {
        val fields = record.jsonObject
        fun text(name: String) = fields[name]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

        val synced = text("syncedLyrics")?.let(LrcParser::parse)
        if (!synced.isNullOrEmpty()) return Lyrics.Synced(synced)
        text("plainLyrics")?.let { return Lyrics.Plain(it.trim().lines()) }
        return if (fields["instrumental"]?.jsonPrimitive?.booleanOrNull == true) Lyrics.Instrumental else null
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}

private suspend fun httpsGet(url: String): HttpReply = withContext(Dispatchers.IO) {
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty("User-Agent", "lyrics-client/1.0")
        val code = connection.responseCode
        val body = if (code == HttpURLConnection.HTTP_OK) {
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
        } else {
            ""
        }
        HttpReply(code, body)
    } finally {
        connection.disconnect()
    }
}
