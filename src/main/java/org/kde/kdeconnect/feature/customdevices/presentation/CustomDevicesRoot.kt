/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.customdevices.presentation.components.AddDeviceForm
import org.kde.kdeconnect.feature.customdevices.presentation.components.CustomDeviceRow
import org.kde.kdeconnect.feature.customdevices.presentation.components.EditDeviceDialog
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CustomDevicesRoot(
    paddingValues: PaddingValues,
    snackbarHostState: SnackbarHostState,
    viewModel: CustomDevicesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deletedMessage = stringResource(R.string.custom_device_deleted)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(viewModel, snackbarHostState, deletedMessage, undoLabel) {
        viewModel.events.collect { event ->
            when (event) {
                is CustomDevicesEvent.DeviceDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedMessage,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(CustomDevicesAction.UndoDeletion(event.host))
                    }
                }
            }
        }
    }

    CustomDevicesScreen(
        state = state,
        onAction = viewModel::onAction,
        paddingValues = paddingValues,
    )
}

@Composable
fun CustomDevicesScreen(
    state: CustomDevicesState,
    onAction: (CustomDevicesAction) -> Unit,
    paddingValues: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .consumeWindowInsets(paddingValues)
            .imePadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // Until the list is read there is no telling whether it's empty
            if (!state.isLoading) {
                CustomDevicesList(devices = state.devices, onAction = onAction)
            }
        }
        AddDeviceForm(
            form = state.addForm,
            onTextChange = { onAction(CustomDevicesAction.NewHostChange(it)) },
            onAdd = { onAction(CustomDevicesAction.AddDevice) },
            modifier = Modifier.padding(
                start = SpacingTokens.md,
                end = SpacingTokens.md,
                bottom = SpacingTokens.md,
            ),
        )
    }

    state.editForm?.let { form ->
        EditDeviceDialog(
            form = form,
            onTextChange = { onAction(CustomDevicesAction.EditedHostChange(it)) },
            onConfirm = { onAction(CustomDevicesAction.ConfirmEditing) },
            onDismiss = { onAction(CustomDevicesAction.DismissEditing) },
        )
    }
}

@Composable
private fun CustomDevicesList(
    devices: List<CustomDeviceUiModel>,
    onAction: (CustomDevicesAction) -> Unit,
) {
    if (devices.isEmpty()) {
        Text(
            text = stringResource(R.string.custom_device_list_help),
            modifier = Modifier.padding(horizontal = SpacingTokens.lg),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SpacingTokens.md,
                top = SpacingTokens.sm,
                end = SpacingTokens.md,
                bottom = SpacingTokens.md,
            ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.segment),
        ) {
            itemsIndexed(devices, key = { _, device -> device.id }) { index, device ->
                CustomDeviceRow(
                    device = device,
                    shape = segmentShape(index, devices.size),
                    onClick = { onAction(CustomDevicesAction.StartEditing(device.host)) },
                    onDelete = { onAction(CustomDevicesAction.DeleteDevice(device.host)) },
                )
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun CustomDevicesPreview() {
    KdeTheme {
        CustomDevicesScreen(
            state = CustomDevicesState(
                isLoading = false,
                devices = listOfNotNull(
                    DeviceHost.parse("192.168.1.1")?.let { CustomDeviceUiModel(it, PingState.Success(12)) },
                    DeviceHost.parse("kde-laptop.local")?.let { CustomDeviceUiModel(it) },
                ),
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}

@KdeThemePreviews
@Composable
private fun CustomDevicesEmptyPreview() {
    KdeTheme {
        CustomDevicesScreen(
            state = CustomDevicesState(isLoading = false),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
