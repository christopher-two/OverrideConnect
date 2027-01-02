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
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner

@Composable
fun IdentifyRoot(
    onClose: () -> Unit,
    viewModel: @Composable (owner: ViewModelStoreOwner) -> IdentifyViewModel,
) {
    // It lasts as long as this screen, so that it doesn't remember the last search the next time
    val current = viewModel(rememberViewModelStoreOwner())
    val state by current.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(current) {
        current.events.collect { event ->
            when (event) {
                IdentifyEvent.Close -> currentOnClose()
            }
        }
    }
    BackHandler(onBack = onClose)
    IdentifyScreen(state = state, onAction = current::onAction, onClose = onClose)
}
