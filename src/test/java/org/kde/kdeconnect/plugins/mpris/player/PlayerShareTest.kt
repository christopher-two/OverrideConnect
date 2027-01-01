/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.plugins.mpris.lyrics.LyricLine
import org.kde.kdeconnect.plugins.mpris.lyrics.Lyrics

class PlayerShareTest {
    @Test
    fun aSongIsItsNameAndItsAddress() {
        assertEquals("Song – Band\nhttps://example.com/1", songShareText("Song", "Band", "https://example.com/1"))
        assertEquals("Song", songShareText("Song", "", null))
    }

    @Test
    fun lyricsGoUnderTheNameWithBreaksAsEmptyLines() {
        val lyrics = Lyrics.Synced(
            listOf(LyricLine(0, "♪"), LyricLine(10, "first verse"), LyricLine(20, "♪"), LyricLine(30, "second verse"))
        )
        assertEquals("Song – Band\n\nfirst verse\n\nsecond verse", lyricsShareText("Song", "Band", lyrics))
        assertEquals("Song\n\none\ntwo", lyricsShareText("Song", "", Lyrics.Plain(listOf("one", "two"))))
    }

    @Test
    fun thereIsNothingToShareWithoutWords() {
        for (lyrics in listOf(Lyrics.Instrumental, Lyrics.NotFound, Lyrics.Failed)) {
            assertNull(lyricsShareText("Song", "Band", lyrics))
        }
    }
}
