/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.usecase.GetEpisodesUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetShowUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SavePickUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SearchCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetCatalogConsentUseCase

class IdentifyViewModel(
    private val start: IdentifyStart,
    observeCatalogConsent: ObserveCatalogConsentUseCase,
    private val setCatalogConsent: SetCatalogConsentUseCase,
    private val searchCatalog: SearchCatalogUseCase,
    private val getShow: GetShowUseCase,
    private val getEpisodes: GetEpisodesUseCase,
    private val savePick: SavePickUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        IdentifyState(name = start.name, site = start.site, season = start.season, episode = start.episode)
    )
    val state: StateFlow<IdentifyState> = _state.asStateFlow()

    private val _events = Channel<IdentifyEvent>(Channel.BUFFERED)
    val events: Flow<IdentifyEvent> = _events.receiveAsFlow()

    init {
        observeCatalogConsent()
            .onEach { isAllowed -> _state.update { it.copy(isAllowed = isAllowed) } }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            _state.map { it.name to (it.isAllowed == true) }.distinctUntilChanged()
                .collectLatest { (name, isAllowed) -> search(name.takeIf { isAllowed }.orEmpty()) }
        }
        viewModelScope.launch {
            _state.map { it.chosen }.distinctUntilChanged().collectLatest(::loadShow)
        }
        viewModelScope.launch {
            _state.map { it.show?.id to it.season }.distinctUntilChanged()
                .collectLatest { (showId, season) -> loadEpisodes(showId, season) }
        }
    }

    fun onAction(action: IdentifyAction) {
        when (action) {
            is IdentifyAction.ChangeName -> _state.update { it.copy(name = action.name, chosen = null) }
            is IdentifyAction.ToggleResult ->
                _state.update { it.copy(chosen = action.result.takeIf { result -> result != it.chosen }) }
            is IdentifyAction.ChooseSeason ->
                if (action.number != _state.value.season) {
                    _state.update { it.copy(season = action.number, episode = 0) }
                }
            is IdentifyAction.ChooseEpisode -> _state.update { it.copy(episode = action.number) }
            IdentifyAction.Confirm -> _state.value.pick?.let { pick ->
                savePick(start.queryKey, pick)
                _events.trySend(IdentifyEvent.Close)
            }
            is IdentifyAction.SetConsent -> {
                setCatalogConsent(action.isAllowed)
                if (!action.isAllowed) _events.trySend(IdentifyEvent.Close)
            }
        }
    }

    private suspend fun search(name: String) {
        if (name.isBlank()) {
            _state.update { it.copy(results = emptyList(), searchedName = null) }
            return
        }
        // The user is still writing
        delay(TYPING_PAUSE_MS)
        val found = searchCatalog(name)
        _state.update { state ->
            val results = found.orEmpty()
            state.copy(
                results = results,
                searchedName = name,
                hasFailed = found == null,
                // What was recognized comes already chosen
                chosen = state.chosen ?: results.find { it.isSeries && it.id == start.seriesId },
            )
        }
    }

    private suspend fun loadShow(chosen: CatalogResult?) {
        _state.update { it.copy(show = null, episodes = emptyList()) }
        if (chosen == null || !chosen.isSeries) return
        val show = getShow(chosen.id)
        _state.update { state ->
            val seasons = show?.seasons.orEmpty()
            // The specials are season 0, which is also what there is when none is known
            val isKnown = state.season > 0 || state.episode > 0
            val hasSeason = isKnown && seasons.any { it.number == state.season }
            val first = seasons.find { it.number > 0 } ?: seasons.firstOrNull()
            state.copy(
                show = show,
                hasFailed = show == null,
                season = if (show == null || hasSeason) state.season else first?.number ?: 0,
                episode = if (show == null || hasSeason) state.episode else 0,
            )
        }
    }

    private suspend fun loadEpisodes(showId: Int?, season: Int) {
        _state.update { it.copy(episodes = emptyList()) }
        if (showId == null) return
        val episodes = getEpisodes(showId, season)
        _state.update { it.copy(episodes = episodes.orEmpty(), hasFailed = episodes == null) }
    }

    private companion object {
        const val TYPING_PAUSE_MS = 400L
    }
}
