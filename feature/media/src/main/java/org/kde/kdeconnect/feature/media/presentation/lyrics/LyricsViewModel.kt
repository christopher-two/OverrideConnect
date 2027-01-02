/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.usecase.EnableLyricsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveLyricsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class LyricsViewModel(
    observeLyrics: ObserveLyricsUseCase,
    private val enableLyrics: EnableLyricsUseCase,
) : ViewModel() {

    private val song = MutableStateFlow<SongKey?>(null)
    private val attempts = MutableStateFlow(0)

    private val _state = MutableStateFlow(LyricsState())
    val state: StateFlow<LyricsState> = _state.asStateFlow()

    init {
        combine(song, attempts) { song, _ -> song }
            .flatMapLatest { observeLyrics(it) }
            .onEach { lookup -> _state.update { it.copy(lookup = lookup) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: LyricsAction) {
        when (action) {
            is LyricsAction.Listen -> song.value = action.song
            LyricsAction.Enable -> enableLyrics()
            LyricsAction.Retry -> attempts.update { it + 1 }
        }
    }
}
