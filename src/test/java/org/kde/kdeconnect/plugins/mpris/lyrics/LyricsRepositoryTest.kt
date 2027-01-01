/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.lyrics

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class LyricsRepositoryTest {
    private val song = SongKey("A song & more", "Someone", "An album", 200)

    @Test
    fun usesTheExactMatchAndRemembersIt() = runBlocking {
        val asked = mutableListOf<String>()
        val repository = LyricsRepository { url ->
            asked += url
            HttpReply(200, """{"syncedLyrics":"[00:01.00] hello","plainLyrics":"hello","instrumental":false}""")
        }

        assertEquals(Lyrics.Synced(listOf(LyricLine(1_000, "hello"))), repository.lyrics(song))
        repository.lyrics(song)

        assertEquals(1, asked.size)
        assertTrue(asked.single().startsWith("https://lrclib.net/api/get?"))
        assertTrue("track_name=A+song+%26+more" in asked.single())
    }

    @Test
    fun searchRejectsSongsOfAnotherLength() = runBlocking {
        val repository = LyricsRepository { url ->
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

        assertEquals(Lyrics.Plain(listOf("right one")), repository.lyrics(song))
    }

    @Test
    fun aFailureIsNotRemembered() = runBlocking {
        var online = false
        val repository = LyricsRepository {
            if (!online) throw IOException("offline")
            HttpReply(200, """{"instrumental":true}""")
        }

        assertEquals(Lyrics.Failed, repository.lyrics(song))
        online = true
        assertEquals(Lyrics.Instrumental, repository.lyrics(song))
    }
}
