/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.media.FakeLyricsRepository
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.usecase.EnableLyricsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveLyricsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class LyricsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val song = SongKey("Song", "Band", "Album", 200)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(repository: FakeLyricsRepository) =
        LyricsViewModel(ObserveLyricsUseCase(repository, testDispatchers(dispatcher)), EnableLyricsUseCase(repository))

    @Test
    fun nothingIsLookedUpUntilTheUserEnablesIt() = runTest(dispatcher) {
        val repository = FakeLyricsRepository(isEnabled = false)
        val viewModel = viewModel(repository)
        viewModel.onAction(LyricsAction.Listen(song))
        advanceTimeBy(5_000)
        assertEquals(LyricsLookup.Off, viewModel.state.value.lookup)
        assertEquals(emptyList<SongKey>(), repository.asked)

        repository.answer = Lyrics.Instrumental
        viewModel.onAction(LyricsAction.Enable)
        assertEquals(LyricsLookup.Loading, viewModel.state.value.lookup)
        advanceTimeBy(5_000)
        assertEquals(Lyrics.Instrumental, viewModel.state.value.lyrics)
    }

    @Test
    fun songsThatPassQuicklyAreNotLookedUp() = runTest(dispatcher) {
        val repository = FakeLyricsRepository(isEnabled = true)
        val viewModel = viewModel(repository)
        viewModel.onAction(LyricsAction.Listen(song))
        advanceTimeBy(300)
        viewModel.onAction(LyricsAction.Listen(song.copy(title = "Next")))
        advanceTimeBy(5_000)
        assertEquals(listOf("Next"), repository.asked.map { it.title })
    }

    @Test
    fun aFailureCanBeTriedAgain() = runTest(dispatcher) {
        val repository = FakeLyricsRepository(isEnabled = true).apply { answer = Lyrics.Failed }
        val viewModel = viewModel(repository)
        viewModel.onAction(LyricsAction.Listen(song))
        advanceTimeBy(5_000)
        assertEquals(Lyrics.Failed, viewModel.state.value.lyrics)
        repository.answer = Lyrics.Plain(listOf("words"))
        viewModel.onAction(LyricsAction.Retry)
        advanceTimeBy(5_000)
        assertEquals(Lyrics.Plain(listOf("words")), viewModel.state.value.lyrics)
    }
}
