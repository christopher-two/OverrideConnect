/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.usecase.GetSharedFileNameUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ObserveShareTargetsUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ShareContentUseCase

class ShareViewModel(
    private val content: SharedContent,
    private val chosenDeviceId: String?,
    private val savedStateHandle: SavedStateHandle,
    observeShareTargets: ObserveShareTargetsUseCase,
    private val shareContent: ShareContentUseCase,
    getSharedFileName: GetSharedFileNameUseCase,
    private val refreshConnections: RefreshConnectionsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ShareState(content = content, isTargetChosen = chosenDeviceId != null))
    val state: StateFlow<ShareState> = _state.asStateFlow()

    private val _events = Channel<ShareEvent>(Channel.BUFFERED)
    val events: Flow<ShareEvent> = _events.receiveAsFlow()

    init {
        observeShareTargets(content)
            .onEach { targets -> _state.update { it.copy(targets = targets) } }
            .launchIn(viewModelScope)
        if (content is SharedContent.Files) {
            viewModelScope.launch {
                val fileName = getSharedFileName(content)
                _state.update { it.copy(fileName = fileName) }
            }
        }
        when {
            // The process died after sending it: once is enough
            savedStateHandle[KEY_SHARE_STARTED] ?: false ->
                viewModelScope.launch { _events.send(ShareEvent.Finished(ShareResult.Sent)) }
            chosenDeviceId != null -> shareWith(chosenDeviceId)
        }
    }

    fun onAction(action: ShareAction) {
        when (action) {
            ShareAction.ScreenStarted -> if (chosenDeviceId == null) viewModelScope.launch { refreshConnections() }
            ShareAction.Refresh -> refresh()
            is ShareAction.ChooseTarget -> shareWith(action.deviceId)
        }
    }

    private fun shareWith(deviceId: String) {
        if (savedStateHandle[KEY_SHARE_STARTED] ?: false) return
        savedStateHandle[KEY_SHARE_STARTED] = true
        viewModelScope.launch { _events.send(ShareEvent.Finished(shareContent(deviceId, content))) }
    }

    private fun refresh() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            refreshConnections()
            // Devices answer on their own, so there is no end to wait for
            delay(REFRESH_DURATION)
            _state.update { it.copy(isRefreshing = false) }
        }
    }

    private companion object {
        const val KEY_SHARE_STARTED = "share_started"
        val REFRESH_DURATION = 1.5.seconds
    }
}
