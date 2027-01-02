/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.media.domain.model.MediaGuess

class MediaGuesserTest {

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
}
