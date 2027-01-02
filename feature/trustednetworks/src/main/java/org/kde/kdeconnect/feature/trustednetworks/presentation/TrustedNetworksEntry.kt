/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/** @param onClosed called when the user leaves the screen, and so the choices are made */
fun EntryProviderScope<RouteMain>.trustedNetworksEntry(
    viewModel: @Composable () -> TrustedNetworksViewModel,
    onClosed: () -> Unit,
) {
    entry<RouteMain.TrustedNetworks> {
        val activity = LocalActivity.current
        val currentOnClosed by rememberUpdatedState(onClosed)
        DisposableEffect(activity) {
            onDispose {
                // Turning the phone also takes the screen away, but only to bring it back
                if (activity?.isChangingConfigurations != true) currentOnClosed()
            }
        }
        TrustedNetworksRoot(viewModel = viewModel(), paddingValues = LocalShellPadding.current)
    }
}
