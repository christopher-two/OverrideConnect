/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.remote

import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.network.HttpReply
import org.kde.kdeconnect.core.testing.FakeHttpClient
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.model.Show

class TmdbClientTest {

    private val asked = mutableListOf<String>()

    private fun clientOf(vararg replies: Pair<String, String>) = TmdbClient(
        TmdbConfig("key", "http://catalog", "http://pictures", "es-MX"),
        FakeHttpClient { url ->
            asked += url
            replies.find { url.substringBefore('?').endsWith(it.first) }?.let { HttpReply(200, it.second) }
                ?: HttpReply(404, "")
        },
    )

    @Test
    fun readsASeriesWithItsSeasons() = runTest {
        val client = clientOf(
            "/tv/7" to """{"name":"Faro Norte","first_air_date":"2025-01-02","genres":[{"name":"Drama"}],
                "seasons":[{"season_number":2,"episode_count":2}],"last_episode_to_air":null,"poster_path":"/a.jpg"}""",
            "/tv/7/season/2" to """{"episodes":[{"episode_number":1,"name":"Uno","runtime":48},
                {"episode_number":2,"name":"Dos","runtime":null}]}""",
        )
        val image = CatalogPicture("http://pictures", "/a.jpg")
        assertEquals(Show(7, "Faro Norte", "2025", "Drama", image, listOf(Season(2, 2)), null), client.getShow(7))
        assertEquals(listOf(Episode(1, "Uno", 48, null), Episode(2, "Dos", null, null)), client.getEpisodes(7, 2))
    }

    @Test
    fun peopleAreNotResultsAndEachQuestionIsAskedOnce() = runTest {
        val client = clientOf(
            "/search/multi" to """{"results":[{"id":1,"media_type":"person","name":"Someone"},
                {"id":9,"media_type":"tv","name":"Faro Norte"}]}""",
        )
        val found = listOf(CatalogResult(9, isSeries = true, "Faro Norte", "Faro Norte", year = null, image = null))
        assertEquals(found, client.search("Faro Norte", isSeries = null, year = null))
        client.search("Faro Norte", isSeries = null, year = null)
        val url = asked.single()
        assertTrue("query=Faro+Norte" in url && "api_key=key" in url && "language=es-MX" in url)
    }

    @Test
    fun whatIsNotThereFails() = runTest {
        assertTrue(runCatching { clientOf().getFilm(1) }.exceptionOrNull() is IOException)
    }
}
