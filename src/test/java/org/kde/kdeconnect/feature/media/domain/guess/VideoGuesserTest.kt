/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.picture.FakePicture
import org.kde.kdeconnect.feature.media.domain.model.Player

class VideoGuesserTest {

    private fun video(
        player: String,
        title: String = "Something",
        album: String = "",
        url: String = "",
        aspect: Float? = null,
    ) = Player(
        name = player,
        title = title,
        album = album,
        url = url,
        cover = aspect?.let { FakePicture(width = (it * 100).toInt(), height = 100) },
    ).looksLikeVideo()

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
}
