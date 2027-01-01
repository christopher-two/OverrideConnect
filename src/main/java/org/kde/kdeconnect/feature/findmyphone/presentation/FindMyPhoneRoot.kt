/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The phone rings for as long as it's on screen. */
@Composable
fun FindMyPhoneRoot(
    deviceId: String,
    onClose: () -> Unit,
    viewModel: FindMyPhoneViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.onAction(FindMyPhoneAction.StartRinging)
        onStopOrDispose { viewModel.onAction(FindMyPhoneAction.StopRinging) }
    }
    FindMyPhoneScreen(state = state, onClose = onClose)
}
