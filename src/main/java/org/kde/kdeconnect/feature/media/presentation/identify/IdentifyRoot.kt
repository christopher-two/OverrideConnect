/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun IdentifyRoot(start: IdentifyStart, onClose: () -> Unit) {
    // It lasts as long as this screen, so that it doesn't remember the last search the next time
    val viewModel: IdentifyViewModel = koinViewModel(
        viewModelStoreOwner = rememberViewModelStoreOwner(),
        parameters = { parametersOf(start) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                IdentifyEvent.Close -> currentOnClose()
            }
        }
    }
    BackHandler(onBack = onClose)
    IdentifyScreen(state = state, onAction = viewModel::onAction, onClose = onClose)
}
