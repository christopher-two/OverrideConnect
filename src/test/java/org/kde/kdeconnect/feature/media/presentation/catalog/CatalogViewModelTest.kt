/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.media.FakeCatalogRepository
import org.kde.kdeconnect.feature.media.FakePlayerRepository
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.usecase.FindCatalogColorUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.FindMediaInfoUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetFilmUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.OpenPageOnDeviceUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SavePickUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyStart
import org.kde.kdeconnect.feature.media.testFilm
import org.kde.kdeconnect.feature.media.testShow

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val query = CatalogQuery("a", "vlc", "Faro Norte S02E01.mkv", "")
    private val poster = CatalogPicture("http://pictures", "/a.jpg")
    private val catalog = FakeCatalogRepository(
        results = listOf(CatalogResult(7, isSeries = true, "Faro Norte", "Faro Norte", "2025", poster)),
        shows = listOf(testShow(Season(2, 2)).copy(image = poster)),
        episodes = mapOf(2 to listOf(Episode(1, "Uno", 48, null), Episode(2, "Dos", null, null))),
        films = listOf(testFilm(3, "Otra cosa").copy(overview = "All about it")),
    )
    private val players = FakePlayerRepository(remote = null)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() = CatalogViewModel(
        deviceId = "a",
        observeCatalog = ObserveCatalogUseCase(catalog, FindMediaInfoUseCase(catalog), testDispatchers(dispatcher)),
        setCatalogConsent = SetCatalogConsentUseCase(catalog),
        savePick = SavePickUseCase(catalog),
        getFilm = GetFilmUseCase(catalog),
        findCatalogColor = FindCatalogColorUseCase(catalog),
        openPageOnDevice = OpenPageOnDeviceUseCase(players),
    )

    @Test
    fun followsTheVideoAndTakesItsColor() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CatalogAction.Watch(query))
        advanceTimeBy(5_000)
        assertEquals("Uno", (viewModel.state.value.info as MediaInfo.Series).current?.name)
        assertNotNull(viewModel.state.value.color)
        viewModel.onAction(CatalogAction.Watch(null))
        assertEquals(CatalogLookup.Hidden, viewModel.state.value.lookup)
        assertNull(viewModel.state.value.color)
    }

    @Test
    fun movesToTheNextEpisode() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CatalogAction.Watch(query))
        advanceTimeBy(5_000)
        viewModel.onAction(CatalogAction.MoveToEpisode(2))
        advanceTimeBy(5_000)
        val info = viewModel.state.value.info as MediaInfo.Series
        assertEquals("Dos", info.current?.name)
        assertTrue(info.isChosenByHand)
    }

    @Test
    fun identifyingStartsFromWhatWasRecognized() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CatalogAction.Watch(query))
        viewModel.onAction(CatalogAction.Identify)
        // Not found yet, so only its title says something
        assertEquals(IdentifyStart(query.key, null, "Faro Norte", null, 2, 1), viewModel.state.value.identifying)
        advanceTimeBy(5_000)
        viewModel.onAction(CatalogAction.Identify)
        assertEquals(7, viewModel.state.value.identifying?.seriesId)
        viewModel.onAction(CatalogAction.StopIdentifying)
        assertNull(viewModel.state.value.identifying)
    }

    @Test
    fun anOpenFilmIsCompletedWithItsOwnPage() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CatalogAction.OpenFilm(testFilm(3, "Otra cosa")))
        assertEquals("All about it", viewModel.state.value.openFilm?.film?.overview)
        viewModel.onAction(CatalogAction.OpenPageThere(testFilm(3, "Otra cosa")))
        assertEquals(listOf("https://www.themoviedb.org/movie/3"), players.opened)
    }
}
