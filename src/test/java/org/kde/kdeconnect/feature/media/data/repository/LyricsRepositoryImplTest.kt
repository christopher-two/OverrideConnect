/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import androidx.test.core.app.ApplicationProvider
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.network.FakeHttpClient
import org.kde.kdeconnect.core.network.HttpReply
import org.kde.kdeconnect.feature.media.data.remote.LrcLibClient
import org.kde.kdeconnect.feature.media.domain.model.LyricLine
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LyricsRepositoryImplTest {
    private val song = SongKey("A song & more", "Someone", "An album", 200)

    private fun repositoryOf(answer: (url: String) -> HttpReply) = LyricsRepositoryImpl(
        ApplicationProvider.getApplicationContext(),
        LrcLibClient(FakeHttpClient(answer)),
    )

    @Test
    fun usesTheExactMatchAndRemembersIt() = runTest {
        val asked = mutableListOf<String>()
        val repository = repositoryOf { url ->
            asked += url
            HttpReply(200, """{"syncedLyrics":"[00:01.00] hello","plainLyrics":"hello","instrumental":false}""")
        }

        assertEquals(Lyrics.Synced(listOf(LyricLine(1_000, "hello"))), repository.lookUp(song))
        repository.lookUp(song)

        assertEquals(1, asked.size)
        assertTrue(asked.single().startsWith("https://lrclib.net/api/get?"))
        assertTrue("track_name=A+song+%26+more" in asked.single())
    }

    @Test
    fun searchRejectsSongsOfAnotherLength() = runTest {
        val repository = repositoryOf { url ->
            if ("/get?" in url) {
                HttpReply(404, "")
            } else {
                HttpReply(
                    200,
                    """[{"duration":260,"syncedLyrics":"[00:01.00] other version"},
                        {"duration":201.4,"syncedLyrics":null,"plainLyrics":"right one"}]""",
                )
            }
        }

        assertEquals(Lyrics.Plain(listOf("right one")), repository.lookUp(song))
    }

    @Test
    fun aFailureIsNotRemembered() = runTest {
        var online = false
        val repository = repositoryOf {
            if (!online) throw IOException("offline")
            HttpReply(200, """{"instrumental":true}""")
        }

        assertEquals(Lyrics.Failed, repository.lookUp(song))
        online = true
        assertEquals(Lyrics.Instrumental, repository.lookUp(song))
    }
}
