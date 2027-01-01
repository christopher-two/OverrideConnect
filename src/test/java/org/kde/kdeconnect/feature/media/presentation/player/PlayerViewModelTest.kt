/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.picture.FakePicture
import org.kde.kdeconnect.core.picture.FakeSeedColorFinder
import org.kde.kdeconnect.feature.media.FakeAudioOutputRepository
import org.kde.kdeconnect.feature.media.FakeCatalogRepository
import org.kde.kdeconnect.feature.media.FakePlayerRepository
import org.kde.kdeconnect.feature.media.data.repository.VideoMarksRepositoryImpl
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.OutputKind
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.model.VideoMarks
import org.kde.kdeconnect.feature.media.domain.usecase.FindCoverColorUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetContinueUrlUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetMediaRemoteUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveIsIdentifiedUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveMediaRemoteUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveVideoMarksUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SelectPlayerUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SendPlayerCommandUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetPlayerOnScreenUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetVideoModeUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.StepOutputVolumeUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ToggleFullscreenUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ToggleSubtitlesUseCase
import org.kde.kdeconnect.feature.media.testRemote

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val spotify = Player("Spotify", "Song", "Band", "Album", coverUrl = "cover", lengthMs = 200_400, volume = 98)
    private val vlc = Player("vlc", "A.Film.2024.mkv", lengthMs = 7_200_000, volume = 50, isPlaying = true)
    private val players = FakePlayerRepository(testRemote(spotify, vlc))
    private val catalog = FakeCatalogRepository()
    private val outputs = FakeAudioOutputRepository(
        listOf(AudioOutput("out", "Speakers", OutputKind.Speaker, 50, 100, isMuted = false, isInUse = true))
    )
    private val marks = VideoMarksRepositoryImpl()
    private val colors = FakeSeedColorFinder(mapOf("cover" to 1, "other" to 2))

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(playerName: String = ""): PlayerViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return PlayerViewModel(
            deviceId = "a",
            playerName = playerName,
            getMediaRemote = GetMediaRemoteUseCase(players),
            observeMediaRemote = ObserveMediaRemoteUseCase(players, dispatchers),
            sendPlayerCommand = SendPlayerCommandUseCase(players),
            selectPlayer = SelectPlayerUseCase(players),
            setPlayerOnScreen = SetPlayerOnScreenUseCase(players),
            getContinueUrl = GetContinueUrlUseCase(players),
            toggleSubtitles = ToggleSubtitlesUseCase(players, marks),
            toggleFullscreen = ToggleFullscreenUseCase(players, marks),
            setVideoMode = SetVideoModeUseCase(marks),
            observeVideoMarks = ObserveVideoMarksUseCase(marks),
            observeIsIdentified = ObserveIsIdentifiedUseCase(catalog, dispatchers),
            findCoverColor = FindCoverColorUseCase(colors),
            stepOutputVolume = StepOutputVolumeUseCase(outputs),
        )
    }

    @Test
    fun startsWithTheAskedPlayerOrElseTheOneThatPlays() = runTest(dispatcher) {
        assertEquals("Spotify", viewModel("Spotify").state.value.playerName)
        assertEquals("vlc", viewModel("gone").state.value.playerName)
    }

    @Test
    fun keepsTheChosenPlayerWhileItIsThere() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(PlayerAction.SelectPlayer("Spotify"))
        assertEquals(listOf("Spotify"), players.selected)
        players.remote.value = testRemote(spotify, vlc.copy(title = "Other"))
        assertEquals("Spotify", viewModel.state.value.playerName)
        players.remote.value = testRemote(vlc)
        assertEquals("vlc", viewModel.state.value.playerName)
    }

    @Test
    fun closesOnlyIfThereIsNothingFromTheStart() = runTest(dispatcher) {
        val open = viewModel()
        players.remote.value = null
        assertEquals("vlc", open.state.value.player?.name)
        assertEquals(PlayerEvent.Close, viewModel().events.first())
    }

    @Test
    fun aFileOnMeansVideoAndTheUserCanCorrectIt() = runTest(dispatcher) {
        val viewModel = viewModel("vlc")
        assertTrue(viewModel.state.value.isVideo)
        assertNull(viewModel.state.value.song)
        assertEquals("A.Film.2024.mkv", viewModel.state.value.catalogQuery?.title)
        viewModel.onAction(PlayerAction.SetVideoMode(false))
        assertFalse(viewModel.state.value.isVideo)
        assertNull(viewModel.state.value.catalogQuery)
        assertEquals(SongKey("A.Film.2024.mkv", "", "", 7_200), viewModel.state.value.song)
    }

    @Test
    fun theScreenWaitsForTheNewMediaToSettle() = runTest(dispatcher) {
        val viewModel = viewModel("vlc")
        // Between two videos there is no title
        players.remote.value = testRemote(vlc.copy(name = "vlc", title = "", album = "x"))
        advanceTimeBy(10_000)
        assertTrue(viewModel.state.value.isVideo)
        players.remote.value = testRemote(vlc.copy(title = "01 A song.flac"))
        advanceTimeBy(300)
        assertTrue(viewModel.state.value.isVideo)
        advanceTimeBy(200)
        assertFalse(viewModel.state.value.isVideo)
    }

    @Test
    fun whatTheUserIdentifiesIsAVideo() = runTest(dispatcher) {
        players.remote.value = testRemote(Player("Chromium", "Netflix"))
        val viewModel = viewModel()
        assertFalse(viewModel.state.value.isVideo)
        catalog.savePick(viewModel.state.value.titleQuery!!.key, MediaPick(isSeries = false, id = 1))
        assertTrue(viewModel.state.value.isVideo)
    }

    @Test
    fun cinemaIsOnlyForVideosThatCanBeControlled() = runTest(dispatcher) {
        val viewModel = viewModel("vlc")
        viewModel.onAction(PlayerAction.SetCinema(true))
        assertTrue(viewModel.state.value.isCinema)
        players.remote.value = testRemote(vlc, isReachable = false)
        assertFalse(viewModel.state.value.isCinema)
    }

    @Test
    fun theColorStaysUntilTheNextCoverArrives() = runTest(dispatcher) {
        players.remote.value = testRemote(spotify.copy(cover = FakePicture()))
        val viewModel = viewModel()
        assertEquals(1, viewModel.state.value.coverColor)
        players.remote.value = testRemote(spotify.copy(coverUrl = "other"))
        assertEquals(1, viewModel.state.value.coverColor)
        players.remote.value = testRemote(spotify.copy(coverUrl = "other", cover = FakePicture()))
        assertEquals(2, viewModel.state.value.coverColor)
        players.remote.value = testRemote(spotify.copy(coverUrl = ""))
        assertNull(viewModel.state.value.coverColor)
    }

    @Test
    fun volumeKeysFollowWhatIsOnScreen() = runTest(dispatcher) {
        val viewModel = viewModel("Spotify")
        viewModel.onAction(PlayerAction.PressVolumeKey(isUp = true))
        viewModel.onAction(PlayerAction.PressVolumeKey(isUp = false))
        assertEquals(listOf(100, 93), players.sent.map { (it.second as PlayerCommand.SetVolume).volume })
        viewModel.onAction(PlayerAction.OpenSheet(PlayerSheet.Outputs))
        viewModel.onAction(PlayerAction.PressVolumeKey(isUp = true))
        assertEquals(2, players.sent.size)
        assertEquals("out", outputs.sent.single().first)
    }

    @Test
    fun theSheetsCloseWhenTheDeviceGoesAway() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(PlayerAction.OpenSheet(PlayerSheet.Settings))
        players.remote.value = testRemote(spotify, vlc, isReachable = false)
        assertNull(viewModel.state.value.sheet)
    }

    @Test
    fun typesTheKeysOfThePlayerUnlessItOnlyCorrectsTheMark() = runTest(dispatcher) {
        val viewModel = viewModel("vlc")
        viewModel.onAction(PlayerAction.ToggleSubtitles(isTyped = true))
        viewModel.onAction(PlayerAction.ToggleFullscreen(isTyped = false))
        assertEquals(listOf("v"), players.typed)
        assertEquals(VideoMarks(hasSubtitles = true, isFullscreen = true), viewModel.state.value.marks)
    }

    @Test
    fun goingOnHereOpensThePageAndThenPausesThere() = runTest(dispatcher) {
        val viewModel = viewModel("vlc")
        players.continueUrl = "https://youtu.be/abc?t=1"
        viewModel.onAction(PlayerAction.ContinueHere)
        assertEquals(PlayerEvent.OpenUrl("https://youtu.be/abc?t=1"), viewModel.events.first())
        assertEquals(emptyList<Any>(), players.sent)
        viewModel.onAction(PlayerAction.PauseThere)
        assertEquals(listOf("vlc" to PlayerCommand.Pause), players.sent)
    }
}
