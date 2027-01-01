/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.media.FakeCatalogRepository
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.testFilm

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveCatalogUseCaseTest {

    private val film = CatalogResult(3, isSeries = false, "La última marea", "La última marea", "2024", image = null)
    private val seen = mutableListOf<CatalogLookup>()

    private fun TestScope.watch(repository: FakeCatalogRepository, title: String, url: String = "") {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observe = ObserveCatalogUseCase(repository, FindMediaInfoUseCase(repository), testDispatchers(dispatcher))
        backgroundScope.launch(dispatcher) { observe(CatalogQuery("a", "vlc", title, url)).collect { seen += it } }
    }

    private fun repository(consent: Boolean?) =
        FakeCatalogRepository(consent, results = listOf(film), films = listOf(testFilm(3, film.name)))

    @Test
    fun nothingIsAskedUntilTheUserAllowsIt() = runTest {
        val repository = repository(consent = null)
        watch(repository, "La última marea (2024).mkv")
        advanceTimeBy(5_000)
        assertEquals(listOf<CatalogLookup>(CatalogLookup.Ask), seen)
        assertEquals(emptyList<String>(), repository.searched)

        repository.consent.value = true
        advanceTimeBy(5_000)
        assertEquals(testFilm(3, film.name), ((seen.last() as CatalogLookup.Found).info as MediaInfo.Movie).film)

        repository.consent.value = false
        assertEquals(CatalogLookup.Hidden, seen.last())
    }

    @Test
    fun homeVideosAreNeverLookedUpByThemselves() = runTest {
        val repository = repository(consent = true)
        watch(repository, "cumpleaños.mp4")
        advanceTimeBy(5_000)
        assertEquals(listOf<CatalogLookup>(CatalogLookup.Identify()), seen)
        assertEquals(emptyList<String>(), repository.searched)

        repository.savePick(CatalogQuery("a", "vlc", "cumpleaños.mp4", "").key, MediaPick(isSeries = false, id = 3))
        advanceTimeBy(5_000)
        assertTrue((seen.last() as CatalogLookup.Found).info.isChosenByHand)
    }

    @Test
    fun aSiteThatOnlySaysItsNameLetsTheUserSayIt() = runTest {
        watch(repository(consent = true), "Netflix", "https://www.netflix.com/watch/1")
        assertEquals(listOf<CatalogLookup>(CatalogLookup.Identify("Netflix")), seen)
    }

    @Test
    fun withoutAKeyForTheServiceThereIsNothing() = runTest {
        watch(FakeCatalogRepository(isAvailable = false), "La última marea (2024).mkv")
        assertEquals(listOf<CatalogLookup>(CatalogLookup.Hidden), seen)
    }
}
