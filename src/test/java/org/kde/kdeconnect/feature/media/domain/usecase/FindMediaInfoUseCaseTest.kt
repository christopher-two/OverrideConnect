/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.media.FakeCatalogRepository
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.MediaGuess
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.testFilm
import org.kde.kdeconnect.feature.media.testShow

class FindMediaInfoUseCaseTest {

    private val series = CatalogResult(7, isSeries = true, "Faro Norte", "Faro Norte", "2025", image = null)
    private val otherFilm = CatalogResult(3, isSeries = false, "Otra cosa", "Otra cosa", "2001", image = null)
    private val repository = FakeCatalogRepository(
        results = listOf(otherFilm, series),
        shows = listOf(testShow(Season(2, 2))),
        episodes = mapOf(2 to listOf(Episode(1, "Uno", 48, null), Episode(2, "Dos", null, null))),
        films = listOf(testFilm(3, "Otra cosa")),
        recommendations = listOf(testFilm(4, "Sin cartel"), testFilm(5, "Con cartel", CatalogPicture("a", "/b"))),
    )
    private val findMediaInfo = FindMediaInfoUseCase(repository)

    @Test
    fun anEpisodeBringsItsSeason() = runTest {
        val info = findMediaInfo(MediaGuess.Episode("faro norte", 2, 1), pick = null) as MediaInfo.Series
        assertEquals("Uno", info.current?.name)
        assertEquals("Dos", info.next?.name)
        assertFalse(info.isChosenByHand)
        // One that isn't in the season means that it's another series
        assertNull(findMediaInfo(MediaGuess.Episode("faro norte", 2, 9), pick = null))
    }

    @Test
    fun aTitleWithoutItsYearNeedsTheSameName() = runTest {
        assertNull(findMediaInfo(MediaGuess.Film("Marea", null), pick = null))
        assertNotNull(findMediaInfo(MediaGuess.Film("Marea", "2001"), pick = null))
        // A series found by its name alone still needs an episode
        assertNull(findMediaInfo(MediaGuess.Title("Faro Norte"), pick = null))
        assertEquals(3, repository.searched.size)
        assertNull(findMediaInfo(MediaGuess.Skip, pick = null))
        assertEquals(3, repository.searched.size)
    }

    @Test
    fun whatTheUserSaysWins() = runTest {
        val pick = MediaPick(isSeries = false, id = 3)
        val info = findMediaInfo(MediaGuess.Episode("faro norte", 2, 1), pick) as MediaInfo.Movie
        assertTrue(info.isChosenByHand)
        // Without a poster there is nothing to show of it
        assertEquals(listOf("Con cartel"), info.recommended.map { it.name })
    }
}
