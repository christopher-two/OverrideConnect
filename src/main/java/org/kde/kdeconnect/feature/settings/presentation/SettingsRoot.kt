/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.designsystem.theme.ThemePreferences
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ColorSource
import org.kde.kdeconnect.feature.settings.domain.model.ColorSpecVersion
import org.kde.kdeconnect.feature.settings.domain.model.ConnectionSettings
import org.kde.kdeconnect.feature.settings.domain.model.ContrastLevel
import org.kde.kdeconnect.feature.settings.domain.model.PaletteStyle
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.model.ThemeMode
import org.kde.kdeconnect.feature.settings.presentation.components.AppearanceSection
import org.kde.kdeconnect.feature.settings.presentation.components.BluetoothPermissionDialog
import org.kde.kdeconnect.feature.settings.presentation.components.ConnectionSection
import org.kde.kdeconnect.feature.settings.presentation.components.HelpSection
import org.kde.kdeconnect.feature.settings.presentation.components.RenameDeviceDialog
import org.kde.kdeconnect.feature.settings.presentation.components.ThisPhoneSection
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoot(
    paddingValues: PaddingValues,
    onOpenTrustedNetworks: () -> Unit,
    onOpenCustomDevices: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val bluetoothPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.isNotEmpty() && results.values.all { it }) {
            viewModel.onAction(SettingsAction.SetBluetoothEnabled(true))
        }
    }
    val logFileLauncher = rememberLauncherForActivityResult(CreateFileResultContract()) { uri ->
        uri?.let { viewModel.onAction(SettingsAction.ExportLogs(it.toString())) }
    }

    LaunchedEffect(viewModel, bluetoothPermissionsLauncher) {
        viewModel.events.collect { event ->
            when (event) {
                SettingsEvent.RequestBluetoothPermissions -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    bluetoothPermissionsLauncher.launch(
                        arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
                    )
                }
            }
        }
    }

    SettingsScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenNotificationSettings = {
            context.startActivity(
                Intent("android.settings.APP_NOTIFICATION_SETTINGS")
                    .putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
            )
        },
        onOpenTrustedNetworks = onOpenTrustedNetworks,
        onOpenCustomDevices = onOpenCustomDevices,
        onExportLogs = {
            try {
                logFileLauncher.launch(CreateFileParams("text/plain", "kdeconnect-log.txt"))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, R.string.no_file_browser, Toast.LENGTH_SHORT).show()
            }
        },
        paddingValues = paddingValues,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenTrustedNetworks: () -> Unit,
    onOpenCustomDevices: () -> Unit,
    onExportLogs: () -> Unit,
    paddingValues: PaddingValues,
) {
    // They are read at the same time and the first frame can do without them
    if (state.appearance == null || state.connection == null || state.notification == null) return
    val onAppearanceChange: (Appearance) -> Unit = { onAction(SettingsAction.ChangeAppearance(it)) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        // Extra bottom space so the last group clears the floating bottom toolbar
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        item {
            ThisPhoneSection(
                deviceName = state.deviceName,
                appearance = state.appearance,
                notification = state.notification,
                onRename = { onAction(SettingsAction.StartRenaming) },
                onAppearanceChange = onAppearanceChange,
                onNotificationVisibleChange = { onAction(SettingsAction.SetNotificationVisible(it)) },
                onOpenNotificationSettings = onOpenNotificationSettings,
            )
        }
        item {
            AppearanceSection(appearance = state.appearance, onAppearanceChange = onAppearanceChange)
        }
        item {
            ConnectionSection(
                connection = state.connection,
                onOpenTrustedNetworks = onOpenTrustedNetworks,
                onOpenCustomDevices = onOpenCustomDevices,
                onBluetoothEnabledChange = { onAction(SettingsAction.SetBluetoothEnabled(it)) },
            )
        }
        item { HelpSection(onExportLogs = onExportLogs) }
    }

    state.renameForm?.let { form ->
        RenameDeviceDialog(
            form = form,
            onNameChange = { onAction(SettingsAction.NameChange(it)) },
            onConfirm = { onAction(SettingsAction.ConfirmRenaming) },
            onDismiss = { onAction(SettingsAction.CancelRenaming) },
        )
    }
    if (state.isBluetoothPermissionExplained) {
        BluetoothPermissionDialog(
            onConfirm = { onAction(SettingsAction.AcceptBluetoothExplanation) },
            onDismiss = { onAction(SettingsAction.DismissBluetoothExplanation) },
        )
    }
}

@KdeThemePreviews
@Composable
private fun SettingsPreview() {
    KdeTheme {
        SettingsScreen(
            state = SettingsState(
                deviceName = "Phone",
                appearance = Appearance(
                    themeMode = ThemeMode.System,
                    colorSource = ColorSource.Custom,
                    canUseWallpaper = true,
                    seedColor = ThemePreferences.DEFAULT_SEED_COLOR,
                    paletteStyle = PaletteStyle.TonalSpot,
                    contrast = ContrastLevel.Default,
                    colorSpec = ColorSpecVersion.Spec2021,
                ),
                connection = ConnectionSettings(
                    isAnyNetworkTrusted = true,
                    customHostCount = 2,
                    isBluetoothEnabled = false,
                ),
                notification = ServiceNotification.ManagedBySystem,
            ),
            onAction = {},
            onOpenNotificationSettings = {},
            onOpenTrustedNetworks = {},
            onOpenCustomDevices = {},
            onExportLogs = {},
            paddingValues = PaddingValues(),
        )
    }
}
