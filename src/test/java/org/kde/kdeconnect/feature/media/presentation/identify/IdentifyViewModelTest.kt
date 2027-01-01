/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.media.FakeCatalogRepository
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.usecase.GetEpisodesUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetShowUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SavePickUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SearchCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.testShow

@OptIn(ExperimentalCoroutinesApi::class)
class IdentifyViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val series = CatalogResult(7, isSeries = true, "Faro Norte", "Faro Norte", "2025", image = null)
    private val film = CatalogResult(3, isSeries = false, "Faro", "Faro", "2001", image = null)
    private val catalog = FakeCatalogRepository(
        results = listOf(film, series),
        shows = listOf(testShow(Season(0, 1), Season(1, 1), Season(2, 2))),
        episodes = mapOf(
            1 to listOf(Episode(1, "Primero", 48, null)),
            2 to listOf(Episode(1, "Uno", 48, null), Episode(2, "Dos", null, null)),
        ),
    )

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(start: IdentifyStart) = IdentifyViewModel(
        start = start,
        observeCatalogConsent = ObserveCatalogConsentUseCase(catalog, testDispatchers(dispatcher)),
        setCatalogConsent = SetCatalogConsentUseCase(catalog),
        searchCatalog = SearchCatalogUseCase(catalog),
        getShow = GetShowUseCase(catalog),
        getEpisodes = GetEpisodesUseCase(catalog),
        savePick = SavePickUseCase(catalog),
    )

    @Test
    fun searchesOnceTheUserStopsWriting() = runTest(dispatcher) {
        val viewModel = viewModel(IdentifyStart("key"))
        assertEquals(emptyList<String>(), catalog.searched)
        viewModel.onAction(IdentifyAction.ChangeName("Fa"))
        advanceTimeBy(200)
        viewModel.onAction(IdentifyAction.ChangeName("Faro"))
        advanceTimeBy(1_000)
        assertEquals(listOf("Faro"), catalog.searched)
        assertEquals(listOf(film, series), viewModel.state.value.visibleResults)
    }

    @Test
    fun whatWasRecognizedComesChosen() = runTest(dispatcher) {
        val viewModel = viewModel(IdentifyStart("key", name = "Faro Norte", seriesId = 7, season = 2, episode = 1))
        advanceTimeBy(1_000)
        val state = viewModel.state.value
        assertEquals(listOf(series), state.visibleResults)
        assertEquals(listOf(1, 2), state.seasons.map { it.number })
        assertEquals(MediaPick(isSeries = true, 7, 2, 1), state.pick)
        viewModel.onAction(IdentifyAction.ChooseEpisode(2))
        viewModel.onAction(IdentifyAction.Confirm)
        assertEquals(MediaPick(isSeries = true, 7, 2, 2), catalog.picks.value["key"])
        assertEquals(IdentifyEvent.Close, viewModel.events.first())
    }

    @Test
    fun aSeriesNeedsAnEpisodeAndAFilmDoesNot() = runTest(dispatcher) {
        val viewModel = viewModel(IdentifyStart("key", name = "Faro"))
        advanceTimeBy(1_000)
        viewModel.onAction(IdentifyAction.ToggleResult(series))
        assertEquals(1, viewModel.state.value.season)
        assertNull(viewModel.state.value.pick)
        viewModel.onAction(IdentifyAction.ChooseEpisode(1))
        assertEquals(MediaPick(isSeries = true, 7, 1, 1), viewModel.state.value.pick)
        // Another season starts over
        viewModel.onAction(IdentifyAction.ChooseSeason(2))
        assertNull(viewModel.state.value.pick)
        viewModel.onAction(IdentifyAction.ToggleResult(series))
        assertEquals(listOf(film, series), viewModel.state.value.visibleResults)
        viewModel.onAction(IdentifyAction.ToggleResult(film))
        assertEquals(MediaPick(isSeries = false, 3), viewModel.state.value.pick)
    }

    @Test
    fun saysWhenTheServiceCannotBeReached() = runTest(dispatcher) {
        catalog.isOnline = false
        val viewModel = viewModel(IdentifyStart("key", name = "Faro"))
        advanceTimeBy(1_000)
        assertTrue(viewModel.state.value.hasFailed)
    }

    @Test
    fun nothingIsSearchedWithoutPermission() = runTest(dispatcher) {
        catalog.consent.value = null
        val viewModel = viewModel(IdentifyStart("key", name = "Faro"))
        advanceTimeBy(1_000)
        assertEquals(emptyList<String>(), catalog.searched)
        viewModel.onAction(IdentifyAction.SetConsent(true))
        advanceTimeBy(1_000)
        assertEquals(listOf("Faro"), catalog.searched)
        viewModel.onAction(IdentifyAction.SetConsent(false))
        assertEquals(IdentifyEvent.Close, viewModel.events.first())
    }
}
