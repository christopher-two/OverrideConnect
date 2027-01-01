/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.volume.DEFAULT_MAX_VOLUME
import org.kde.kdeconnect.core.common.volume.DEFAULT_VOLUME_STEP
import org.kde.kdeconnect.core.common.volume.calculateNewVolume
import org.kde.kdeconnect.feature.media.domain.guess.looksLikeVideo
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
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

class PlayerViewModel(
    private val deviceId: String,
    playerName: String,
    getMediaRemote: GetMediaRemoteUseCase,
    observeMediaRemote: ObserveMediaRemoteUseCase,
    private val sendPlayerCommand: SendPlayerCommandUseCase,
    private val selectPlayer: SelectPlayerUseCase,
    private val setPlayerOnScreen: SetPlayerOnScreenUseCase,
    private val getContinueUrl: GetContinueUrlUseCase,
    private val toggleSubtitles: ToggleSubtitlesUseCase,
    private val toggleFullscreen: ToggleFullscreenUseCase,
    private val setVideoMode: SetVideoModeUseCase,
    private val observeVideoMarks: ObserveVideoMarksUseCase,
    private val observeIsIdentified: ObserveIsIdentifiedUseCase,
    private val findCoverColor: FindCoverColorUseCase,
    private val stepOutputVolume: StepOutputVolumeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PlayerState(deviceId, playerName = playerName))
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val _events = Channel<PlayerEvent>(Channel.BUFFERED)
    val events: Flow<PlayerEvent> = _events.receiveAsFlow()

    /** The player that the last guess about the video was for. */
    private var guessedPlayerName: String? = null

    init {
        val remote = getMediaRemote(deviceId)
        if (remote == null) {
            _events.trySend(PlayerEvent.Close)
        } else {
            showRemote(remote)
            // With its color from the first frame, the screen doesn't change it once it's open
            val coverUrl = _state.value.player?.coverUrl.orEmpty()
            _state.update { it.copy(coverColor = findCoverColor.known(coverUrl)) }
            viewModelScope.launch { observeMediaRemote(deviceId).collect { it?.let(::showRemote) } }
            viewModelScope.launch { followVideoGuess() }
            viewModelScope.launch { followVideoMarks() }
            viewModelScope.launch { followIdentification() }
            viewModelScope.launch { followCoverColor() }
        }
    }

    fun onAction(action: PlayerAction) {
        when (action) {
            is PlayerAction.SelectPlayer -> {
                _state.update { it.copy(playerName = action.name) }
                selectPlayer(deviceId, action.name)
            }
            is PlayerAction.Send -> send(action.command)
            is PlayerAction.SetVideoMode -> setVideoMode(deviceId, _state.value.playerName, action.isVideo)
            is PlayerAction.ToggleSubtitles -> toggleSubtitles(deviceId, _state.value.playerName, action.isTyped)
            is PlayerAction.ToggleFullscreen -> toggleFullscreen(deviceId, _state.value.playerName, action.isTyped)
            is PlayerAction.SetCinema -> _state.update { it.copy(isCinemaWanted = action.isOn) }
            is PlayerAction.SetLyricsOpen -> _state.update { it.copy(areLyricsOpen = action.areOpen) }
            is PlayerAction.OpenSheet -> _state.update { it.copy(sheet = action.sheet) }
            PlayerAction.CloseSheet -> _state.update { it.copy(sheet = null) }
            PlayerAction.ContinueHere -> getContinueUrl(deviceId, _state.value.playerName)?.let { url ->
                _events.trySend(PlayerEvent.OpenUrl(url))
            }
            PlayerAction.PauseThere -> send(PlayerCommand.Pause)
            is PlayerAction.PressVolumeKey -> stepVolume(action.isUp)
            is PlayerAction.SetOnScreen -> setPlayerOnScreen(deviceId, action.isOnScreen)
        }
    }

    private fun send(command: PlayerCommand) = sendPlayerCommand(deviceId, _state.value.playerName, command)

    /** The keys follow whichever volume is on screen. */
    private fun stepVolume(isUp: Boolean) {
        if (_state.value.sheet == PlayerSheet.Outputs) return stepOutputVolume(deviceId, isUp)
        val volume = _state.value.player?.volume ?: return
        val step = if (isUp) DEFAULT_VOLUME_STEP else -DEFAULT_VOLUME_STEP
        val newVolume = calculateNewVolume(volume, DEFAULT_MAX_VOLUME, step)
        if (newVolume != volume) send(PlayerCommand.SetVolume(newVolume))
    }

    private fun showRemote(remote: MediaRemote) = _state.update { state ->
        val isStillThere = remote.player(state.playerName) != null
        state.copy(
            remote = remote,
            playerName = if (isStillThere) state.playerName else remote.mainPlayerName ?: state.playerName,
            sheet = state.sheet.takeIf { remote.device.isReachable },
        )
    }

    private suspend fun followVideoGuess() = _state
        .map { state ->
            val player = state.player
            VideoSign(
                playerName = state.playerName,
                isVideo = player?.looksLikeVideo() == true,
                isCoverPending = player != null && player.cover == null && player.coverUrl.isNotEmpty(),
                isUntitled = player?.title.isNullOrEmpty(),
            )
        }
        .distinctUntilChanged()
        .collectLatest { sign ->
            if (sign.playerName == guessedPlayerName) {
                // Between two videos, and after the last one, there is no title: the screen stays as it was
                if (sign.isUntitled) return@collectLatest
                // Players report new media in several messages and its picture later: let them settle
                delay(if (sign.isCoverPending) COVER_SETTLE_MS else SETTLE_MS)
            }
            guessedPlayerName = sign.playerName
            _state.update { it.copy(isGuessedVideo = sign.isVideo) }
        }

    private suspend fun followVideoMarks() = _state
        .map { it.playerName }
        .distinctUntilChanged()
        .collectLatest { name ->
            observeVideoMarks(deviceId, name).collect { marks -> _state.update { it.copy(marks = marks) } }
        }

    private suspend fun followIdentification() = _state
        .map { it.titleQuery }
        .distinctUntilChanged()
        .collectLatest { query ->
            if (query == null) return@collectLatest _state.update { it.copy(isIdentified = false) }
            observeIsIdentified(query).collect { isIdentified ->
                _state.update { it.copy(isIdentified = isIdentified) }
            }
        }

    private suspend fun followCoverColor() = _state
        .map { it.player?.coverUrl.orEmpty() to it.player?.cover }
        .distinctUntilChanged()
        .collectLatest { (url, cover) ->
            // While the next cover is still on its way, the last color stays
            if (cover == null && url.isNotEmpty()) return@collectLatest
            val color = cover?.let { findCoverColor(url, it) }
            _state.update { it.copy(coverColor = color) }
        }

    private companion object {
        const val SETTLE_MS = 400L
        const val COVER_SETTLE_MS = 2_000L
    }
}
