/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.KdeCard
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun WidgetDeviceRoot(
    widgetId: Int,
    paddingValues: PaddingValues,
    onDeviceAssigned: () -> Unit,
    viewModel: WidgetDeviceViewModel = koinViewModel { parametersOf(widgetId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnDeviceAssigned by rememberUpdatedState(onDeviceAssigned)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                WidgetDeviceEvent.DeviceAssigned -> currentOnDeviceAssigned()
            }
        }
    }
    val title = stringResource(R.string.pairing_title)
    ScreenChromeEffect(remember(title) { ScreenChrome(title = title) })

    WidgetDeviceScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@Composable
fun WidgetDeviceScreen(
    state: WidgetDeviceState,
    onAction: (WidgetDeviceAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val devices = state.devices ?: return
    if (devices.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(SpacingTokens.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.device_list_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            items(items = devices, key = { it.id }) { device ->
                KdeCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAction(WidgetDeviceAction.ChooseDevice(device.id)) },
                ) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(SpacingTokens.md),
                    )
                }
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun WidgetDevicePreview() {
    KdeTheme {
        WidgetDeviceScreen(
            state = WidgetDeviceState(listOf(WidgetDevice("1", "Studio Laptop"), WidgetDevice("2", "Desktop"))),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
