/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.GetSeekerNameUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StartRingingUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StopRingingUseCase

class FindMyPhoneViewModel(
    private val deviceId: String,
    getSeekerName: GetSeekerNameUseCase,
    private val startRinging: StartRingingUseCase,
    private val stopRinging: StopRingingUseCase,
) : ViewModel() {

    val state: StateFlow<FindMyPhoneState>
        field = MutableStateFlow(FindMyPhoneState(deviceName = getSeekerName(deviceId).orEmpty()))

    fun onAction(action: FindMyPhoneAction) = when (action) {
        FindMyPhoneAction.StartRinging -> startRinging(deviceId)
        FindMyPhoneAction.StopRinging -> stopRinging(deviceId)
    }
}
