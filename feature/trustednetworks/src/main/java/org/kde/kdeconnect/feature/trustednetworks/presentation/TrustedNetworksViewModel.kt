/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.kde.kdeconnect.feature.trustednetworks.domain.model.SetAnyNetworkTrustedResult
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.AddTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.GetTrustedNetworksUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.RemoveTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.SetAnyNetworkTrustedUseCase

class TrustedNetworksViewModel(
    private val getTrustedNetworks: GetTrustedNetworksUseCase,
    private val setAnyNetworkTrusted: SetAnyNetworkTrustedUseCase,
    private val addTrustedNetwork: AddTrustedNetworkUseCase,
    private val removeTrustedNetwork: RemoveTrustedNetworkUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TrustedNetworksState())
    val state: StateFlow<TrustedNetworksState> = _state.asStateFlow()

    private val _events = Channel<TrustedNetworksEvent>(Channel.BUFFERED)
    val events: Flow<TrustedNetworksEvent> = _events.receiveAsFlow()

    /** Changes are applied one at a time and in order, as each one reads the list and writes it back. */
    private val changes = Mutex()

    init {
        change { }
    }

    fun onAction(action: TrustedNetworksAction) {
        when (action) {
            is TrustedNetworksAction.TrustAnyNetworkChange -> change { trustAnyNetwork(action.trusted) }
            is TrustedNetworksAction.AddNetwork -> change { addTrustedNetwork(action.network) }
            is TrustedNetworksAction.RequestDeletion -> _state.update { it.copy(networkToDelete = action.network) }
            TrustedNetworksAction.ConfirmDeletion -> confirmDeletion()
            TrustedNetworksAction.DismissDeletion -> _state.update { it.copy(networkToDelete = null) }
            TrustedNetworksAction.AcceptLocationPermissionDialog -> {
                hideLocationPermissionDialog()
                _events.trySend(TrustedNetworksEvent.RequestLocationPermission)
            }
            TrustedNetworksAction.DismissLocationPermissionDialog -> hideLocationPermissionDialog()
            // The permission was asked for in order to stop trusting any network
            TrustedNetworksAction.LocationPermissionGranted -> change { trustAnyNetwork(false) }
        }
    }

    private suspend fun trustAnyNetwork(trusted: Boolean) {
        if (setAnyNetworkTrusted(trusted) == SetAnyNetworkTrustedResult.LocationPermissionRequired) {
            _state.update { it.copy(isLocationPermissionDialogVisible = true) }
        }
    }

    private fun confirmDeletion() {
        val network = _state.value.networkToDelete ?: return
        _state.update { it.copy(networkToDelete = null) }
        change { removeTrustedNetwork(network) }
    }

    private fun hideLocationPermissionDialog() {
        _state.update { it.copy(isLocationPermissionDialogVisible = false) }
    }

    /** Applies a change and then shows what ended up being stored. */
    private fun change(block: suspend () -> Unit) {
        viewModelScope.launch {
            changes.withLock {
                block()
                val trustedNetworks = getTrustedNetworks()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isAnyNetworkTrusted = trustedNetworks.isAnyNetworkTrusted,
                        networks = trustedNetworks.names,
                        addableNetwork = trustedNetworks.addableNetwork,
                    )
                }
            }
        }
    }
}
