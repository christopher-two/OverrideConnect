/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaKindTest {
    private fun video(
        player: String,
        title: String = "Something",
        album: String = "",
        url: String = "",
        aspect: Float? = null,
    ) = looksLikeVideo(player, title, album, url, aspect)

    @Test
    fun musicAppsAreNeverVideo() {
        assertFalse(video("Spotify", aspect = 1.78f))
        assertFalse(video("Youtube Music", url = "https://www.youtube.com/watch?v=1"))
    }

    @Test
    fun webAddressesDecide() {
        assertTrue(video("Chromium", url = "https://www.youtube.com/watch?v=abc"))
        assertTrue(video("Firefox", url = "https://youtu.be/abc"))
        assertFalse(video("Chromium", url = "https://music.youtube.com/watch?v=abc", aspect = 1.78f))
        assertTrue(video("Chromium", url = "https://www.netflix.com/watch/1"))
        assertFalse(video("Chromium", url = "https://notyoutube.com/watch"))
    }

    @Test
    fun fileNamesDecide() {
        assertTrue(video("VLC", title = "A.Film.2024.mkv"))
        assertFalse(video("VLC", title = "01 A song.flac"))
        assertTrue(video("Some player", url = "file:///home/a/clip.webm"))
    }

    @Test
    fun picturesAndAlbumsHelp() {
        assertTrue(video("Chromium", aspect = 1.78f))
        assertFalse(video("Chromium", aspect = 1f))
        assertFalse(video("Chromium"))
        assertFalse(video("VLC", album = "An album"))
        assertTrue(video("VLC media player"))
        assertTrue(video("mpv", aspect = 1f))
    }

    @Test
    fun subtitleKeyFollowsThePlayer() {
        assertEquals("v", subtitleKey("VLC media player"))
        assertEquals("c", subtitleKey("Chromium"))
    }

    @Test
    fun fileNamesBecomeTitles() {
        assertEquals(
            MediaTitle("El último verano", "2024", "1080p · MKV", isFile = true),
            cleanTitle("El.último.verano.2024.1080p.WEB-DL.x264.mkv"),
        )
        assertEquals(
            MediaTitle("2001 A Space Odyssey", "1968", "MP4", isFile = true),
            cleanTitle("2001 A Space Odyssey (1968).mp4"),
        )
        assertEquals(
            MediaTitle("A show S01E02", null, "720p · MKV", isFile = true),
            cleanTitle("A_show_S01E02_720p.mkv"),
        )
    }

    @Test
    fun otherTitlesStayAsTheyAre() {
        assertEquals(MediaTitle("What happened in 2020. Part 1"), cleanTitle("What happened in 2020. Part 1"))
    }

    @Test
    fun namesTheSite() {
        assertEquals("YouTube", siteName("https://m.youtube.com/watch?v=1"))
        assertEquals(null, siteName("file:///a.mp4"))
    }
}
