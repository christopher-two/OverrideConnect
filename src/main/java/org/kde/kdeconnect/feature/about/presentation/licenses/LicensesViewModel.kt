/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.about.domain.usecase.GetLicensesUseCase

class LicensesViewModel(getLicenses: GetLicensesUseCase) : ViewModel() {

    private val _state = MutableStateFlow(LicensesState())
    val state: StateFlow<LicensesState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = LicensesState(isLoading = false, licenses = getLicenses())
        }
    }
}
