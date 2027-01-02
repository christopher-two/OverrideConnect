/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import org.kde.kdeconnect.core.ui.shell.LocalShellPadding
import org.kde.kdeconnect.core.ui.shell.LocalSnackbarHostState
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

fun EntryProviderScope<RouteMain>.customDevicesEntry(viewModel: @Composable () -> CustomDevicesViewModel) {
    entry<RouteMain.CustomDevices> {
        CustomDevicesRoot(
            viewModel = viewModel(),
            paddingValues = LocalShellPadding.current,
            snackbarHostState = LocalSnackbarHostState.current,
        )
    }
}
