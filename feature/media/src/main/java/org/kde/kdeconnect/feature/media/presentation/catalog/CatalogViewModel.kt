/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.usecase.FindCatalogColorUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetFilmUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.OpenPageOnDeviceUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SavePickUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.presentation.identify.identifyStartOf

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val deviceId: String,
    observeCatalog: ObserveCatalogUseCase,
    private val setCatalogConsent: SetCatalogConsentUseCase,
    private val savePick: SavePickUseCase,
    private val getFilm: GetFilmUseCase,
    private val findCatalogColor: FindCatalogColorUseCase,
    private val openPageOnDevice: OpenPageOnDeviceUseCase,
) : ViewModel() {

    private val query = MutableStateFlow<CatalogQuery?>(null)

    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    private var filmJob: Job? = null

    init {
        query
            .flatMapLatest { query -> query?.let { observeCatalog(it) } ?: flowOf(CatalogLookup.Hidden) }
            .onEach { lookup -> _state.update { it.copy(lookup = lookup) } }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            _state.map { it.info?.themePicture }.distinctUntilChanged().collectLatest { picture ->
                val color = picture?.let { findCatalogColor(it) }
                _state.update { it.copy(color = color) }
            }
        }
    }

    fun onAction(action: CatalogAction) {
        when (action) {
            is CatalogAction.Watch -> query.value = action.query
            is CatalogAction.SetConsent -> setCatalogConsent(action.isAllowed)
            CatalogAction.Identify -> startIdentifying()
            CatalogAction.StopIdentifying -> _state.update { it.copy(identifying = null) }
            is CatalogAction.MoveToEpisode -> moveToEpisode(action.number)
            is CatalogAction.OpenFilm -> openFilm(action.film)
            is CatalogAction.OpenPageThere -> openPageOnDevice(deviceId, action.film.pageUrl)
        }
    }

    /** It's about the title there is now, even if another one starts meanwhile. */
    private fun startIdentifying() {
        val asked = query.value ?: return
        _state.update { it.copy(identifying = identifyStartOf(asked, it.lookup)) }
    }

    private fun moveToEpisode(number: Int) {
        val queryKey = query.value?.key ?: return
        val series = _state.value.info as? MediaInfo.Series ?: return
        savePick(queryKey, MediaPick(isSeries = true, series.show.id, series.season, number))
    }

    /** The list of recommendations says little about each one, its own page says the rest. */
    private fun openFilm(film: Film) {
        val because = (_state.value.info as? MediaInfo.Movie)?.film?.name.orEmpty()
        _state.update { it.copy(openFilm = RecommendedFilm(film, because)) }
        filmJob?.cancel()
        filmJob = viewModelScope.launch {
            val details = getFilm(film.id) ?: return@launch
            _state.update { it.copy(openFilm = RecommendedFilm(details, because)) }
        }
    }
}
