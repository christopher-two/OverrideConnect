/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test
    fun episodesAreReadFromFileNames() {
        assertEquals(MediaGuess.Episode("Faro Norte", 2, 5), guessMedia("Faro.Norte.S02E05.1080p.mkv", ""))
        assertEquals(MediaGuess.Episode("Faro Norte", 2, 5), guessMedia("Faro Norte (2025) - 2x05.mp4", ""))
        assertEquals(MediaGuess.Episode("Faro Norte", 1, 12), guessMedia("Faro Norte T1:E12", ""))
        assertEquals(
            MediaGuess.Episode("Faro Norte", 3, 4),
            guessMedia("Faro Norte - Temporada 3, Capítulo 4 | Netflix", "https://www.netflix.com/watch/1"),
        )
    }

    @Test
    fun releasesAreFilmsAndHomeVideosAreLeftAlone() {
        assertEquals(MediaGuess.Film("La última marea", "2024"), guessMedia("La última marea (2024).mkv", ""))
        assertEquals(MediaGuess.Film("2001 A Space Odyssey", "1968"), guessMedia("2001.A.Space.Odyssey.1968.mkv", ""))
        assertEquals(MediaGuess.Unsure, guessMedia("VID_20240101_120000.mp4", ""))
        assertEquals(MediaGuess.Unsure, guessMedia("cumpleaños.mp4", ""))
    }

    @Test
    fun streamingSitesAndOtherPages() {
        val netflix = "https://www.netflix.com/watch/1"
        assertEquals(MediaGuess.Unnamed("Netflix"), guessMedia("Netflix", netflix))
        assertEquals(MediaGuess.Unnamed("Netflix"), guessMedia("Netflix", ""))
        assertEquals(MediaGuess.Title("La última marea"), guessMedia("La última marea - Netflix", netflix))
        assertEquals(MediaGuess.Skip, guessMedia("Faro Norte S02E05", "https://www.youtube.com/watch?v=1"))
        assertEquals(MediaGuess.Skip, guessMedia("Cancion.mp3", ""))
        assertEquals(MediaGuess.Unsure, guessMedia("Cómo suenan las ballenas", ""))
        // A resolution is not a season and an episode
        assertEquals(MediaGuess.Unsure, guessMedia("Fondo de pantalla 1920x1080", ""))
    }

    private val show = Show(
        id = 7, name = "Faro Norte", year = "2025", genre = "Drama", image = null,
        seasons = listOf(Season(0, 2, null), Season(1, 8, null), Season(2, 8, null), Season(3, 8, null), Season(4, 8, null)),
        lastAired = 3 to 8,
    )

    @Test
    fun onlyShownEpisodesAreStillToWatch() {
        assertEquals(3 to 11, remainingEpisodes(show, 2, 5))
        assertEquals(0 to 0, remainingEpisodes(show, 3, 8))
        assertEquals(3 to 19, remainingEpisodes(show.copy(lastAired = null), 2, 5))
    }

    private fun client(replies: Map<String, String>, asked: MutableList<String> = mutableListOf()) =
        TmdbClient("key", "http://catalog", "es-MX") { url, _ ->
            asked += url
            replies.entries.firstOrNull { url.substringBefore('?').endsWith(it.key) }?.value
                ?: throw java.io.IOException("HTTP 404")
        }

    @Test
    fun anEpisodeBringsItsSeason() = runBlocking {
        val client = client(
            mapOf(
                "/search/tv" to """{"results":[{"id":7,"name":"Faro Norte","first_air_date":"2025-01-02"}]}""",
                "/tv/7" to """{"name":"Faro Norte","first_air_date":"2025-01-02","genres":[{"name":"Drama"}],
                    "seasons":[{"season_number":2,"episode_count":2}],"last_episode_to_air":null,"poster_path":null}""",
                "/tv/7/season/2" to """{"episodes":[{"episode_number":1,"name":"Uno","runtime":48},
                    {"episode_number":2,"name":"Dos","runtime":null}]}""",
            )
        )
        val info = client.lookUp(MediaGuess.Episode("faro norte", 2, 1), pick = null) as MediaInfo.Series
        assertEquals("Uno", info.current?.name)
        assertEquals("Dos", info.next?.name)
        assertNull(info.next?.minutes)
        assertNull(client.lookUp(MediaGuess.Episode("faro norte", 2, 9), pick = null))
    }

    @Test
    fun aTitleWithoutItsYearNeedsTheSameName() = runBlocking {
        val asked = mutableListOf<String>()
        val client = client(
            mapOf(
                "/search/movie" to """{"results":[{"id":3,"title":"Otra cosa","release_date":"2001-01-01"}]}""",
                "/search/multi" to """{"results":[{"id":9,"media_type":"tv","name":"Faro Norte"}]}""",
            ),
            asked,
        )
        assertNull(client.lookUp(MediaGuess.Film("Marea", null), pick = null))
        // A series found by its name alone still needs an episode
        assertNull(client.lookUp(MediaGuess.Title("Faro Norte"), pick = null))
        assertNull(client.lookUp(MediaGuess.Skip, pick = null))
        assertEquals(2, asked.size)
        assertTrue(asked.all { "api_key=key" in it && "language=es-MX" in it })
    }
}
