/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.screen.customdevices

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.kde.kdeconnect.DeviceHost
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.KdeRowAction
import org.kde.kdeconnect.ui.compose.KdeRowIcon
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect.ui.compose.components.KdeThemePreviews
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDevicesRoute(
    onNavigateUp: () -> Unit,
    viewModel: CustomDevicesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(R.string.undo)
    val deletedLabel = stringResource(R.string.custom_device_deleted)

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowUndoSnackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedLabel,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreDevice(event.deletedHost)
                    }
                }
            }
        }
    }

    CustomDevicesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateUp = onNavigateUp,
        onAddClicked = viewModel::openAddDialog,
        onDeviceClicked = viewModel::openEditDialog,
        onDeviceDismissed = viewModel::onDeviceDismissed,
        onDialogConfirm = viewModel::onDialogConfirmed,
        onDialogDismiss = viewModel::onDialogDismissed
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomDevicesScreen(
    uiState: CustomDevicesUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateUp: () -> Unit,
    onAddClicked: () -> Unit,
    onDeviceClicked: (String) -> Unit,
    onDeviceDismissed: (String) -> Unit,
    onDialogConfirm: (String) -> SaveResult,
    onDialogDismiss: () -> Unit
) {
    val invalidLabel = stringResource(R.string.device_host_invalid)
    val duplicateLabel = stringResource(R.string.device_host_duplicate)
    var newHost by rememberSaveable { mutableStateOf("") }
    var addError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.custom_devices_title),
                subTitle = stringResource(R.string.custom_devices_subtitle),
                navIconDescription = stringResource(
                    R.string.navigate_up
                ),
                navIconOnClick = onNavigateUp
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.devices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.custom_device_list_help),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    itemsIndexed(
                        items = uiState.devices,
                        key = { _, model -> model.id }
                    ) { index, model ->
                        CustomDeviceItem(
                            model = model,
                            shape = segmentShape(index, uiState.devices.size),
                            onClick = { onDeviceClicked(model.id) },
                            onDismissed = { onDeviceDismissed(model.id) }
                        )
                    }
                }
            }

            // Add section: filled host field and a large button. Adds directly, same validation as before.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(
                    value = newHost,
                    onValueChange = {
                        newHost = it
                        addError = null
                    },
                    label = { Text(stringResource(R.string.add_device_hint)) },
                    placeholder = { Text(stringResource(R.string.add_device_placeholder)) },
                    isError = addError != null,
                    supportingText = addError?.let { msg ->
                        { Text(msg, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {}),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        // Sets the add state in the view model, then saves; on failure the state is reset.
                        onAddClicked()
                        when (onDialogConfirm(newHost)) {
                            SaveResult.Success -> {
                                newHost = ""
                                addError = null
                            }
                            SaveResult.InvalidHost -> {
                                onDialogDismiss()
                                addError = invalidLabel
                            }
                            SaveResult.Duplicate -> {
                                onDialogDismiss()
                                addError = duplicateLabel
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.LargeContainerHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.LargeIconSize),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.add_device_dialog_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }

    val dialogState = uiState.dialogState
    if (dialogState is DialogState.Editing) {
        AddEditDeviceDialog(
            dialogState = dialogState,
            onConfirm = onDialogConfirm,
            onDismiss = onDialogDismiss
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomDeviceItem(
    model: DeviceHostUiModel,
    shape: Shape,
    onClick: () -> Unit,
    onDismissed: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    SwipeToDismissBox(
        state = dismissState,
        modifier = Modifier.clip(shape),
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            ) {
                Icon(
                    AppIcons.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        },
        onDismiss = { onDismissed() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceBright)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KdeRowIcon(icon = AppIcons.Monitor)
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = model.host.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                val statusText = when (val ping = model.pingState) {
                    is PingState.InProgress -> stringResource(R.string.ping_in_progress)
                    is PingState.Success -> stringResource(R.string.ping_result, ping.latencyMs)
                    is PingState.Failed -> stringResource(R.string.ping_failed)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            KdeRowAction(
                icon = AppIcons.Delete,
                contentDescription = stringResource(R.string.custom_device_delete),
                modifier = Modifier.clickable(onClick = onDismissed),
            )
        }
    }
}

@Composable
private fun AddEditDeviceDialog(
    dialogState: DialogState,
    onConfirm: (String) -> SaveResult,
    onDismiss: () -> Unit
) {
    val initialText = when (dialogState) {
        DialogState.AddingNew -> ""
        is DialogState.Editing -> dialogState.initialText
        DialogState.Hidden -> ""
    }

    var text by rememberSaveable { mutableStateOf(initialText) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val invalidLabel = stringResource(R.string.device_host_invalid)
    val duplicateLabel = stringResource(R.string.device_host_duplicate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_device_dialog_title)) },
        text = {
            TextField(
                value = text,
                onValueChange = {
                    text = it
                    errorMessage = null
                },
                label = { Text(stringResource(R.string.add_device_hint)) },
                isError = errorMessage != null,
                supportingText = errorMessage?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when (onConfirm(text)) {
                        SaveResult.Success -> Unit // Do Nothing
                        SaveResult.InvalidHost -> errorMessage = invalidLabel
                        SaveResult.Duplicate -> errorMessage = duplicateLabel
                    }
                }
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@KdeThemePreviews
@Composable
private fun CustomDevicesScreenPreview() {
    KdeTheme(context = LocalContext.current) {
        CustomDevicesScreen(
            uiState = CustomDevicesUiState(
                devices = listOf(
                    DeviceHostUiModel(
                        host = DeviceHost.toDeviceHostOrNull("192.168.1.1")!!,
                        pingState = PingState.Success(latencyMs = 12)
                    ),
                    DeviceHostUiModel(
                        host = DeviceHost.toDeviceHostOrNull("kde-laptop.local")!!,
                        pingState = PingState.InProgress
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateUp = {},
            onAddClicked = {},
            onDeviceClicked = {},
            onDeviceDismissed = {},
            onDialogConfirm = { SaveResult.Success },
            onDialogDismiss = {}
        )
    }
}

@KdeThemePreviews
@Composable
private fun CustomDevicesScreenEmptyPreview() {
    KdeTheme(context = LocalContext.current) {
        CustomDevicesScreen(
            uiState = CustomDevicesUiState(devices = emptyList()),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateUp = {},
            onAddClicked = {},
            onDeviceClicked = {},
            onDeviceDismissed = {},
            onDialogConfirm = { SaveResult.Success },
            onDialogDismiss = {}
        )
    }
}
