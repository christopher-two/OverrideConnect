/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.helpers.CreateFileParams
import org.kde.kdeconnect.helpers.CreateFileResultContract
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.helpers.NotificationHelper
import org.kde.kdeconnect.ui.CustomDevicesActivity
import org.kde.kdeconnect.ui.SettingsKeys
import org.kde.kdeconnect.ui.ThemeUtil
import org.kde.kdeconnect.ui.TrustedNetworksActivity
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect_tp.BuildConfig
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences

@Composable
fun SettingsRoute(onOpenDrawer: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) {
        DefaultPreferences.get(context)
    }
    val coroutineScope = rememberCoroutineScope()

    var deviceName by remember { mutableStateOf(DeviceHelper.getDeviceName(context)) }
    var themeValue by remember {
        mutableStateOf(preferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE) ?: ThemeUtil.DEFAULT_MODE)
    }
    var bluetoothEnabled by remember {
        mutableStateOf(preferences.getBoolean(SettingsKeys.KEY_BLUETOOTH_ENABLED, false))
    }
    var persistentNotificationEnabled by remember {
        mutableStateOf(NotificationHelper.isPersistentNotificationEnabled(context))
    }
    var customDevicesCount by remember {
        mutableStateOf(CustomDevicesActivity.getCustomDeviceList(context).size)
    }

    var showRenameDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showBluetoothPermissionDialog by remember { mutableStateOf(false) }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            when (key) {
                null, DeviceHelper.KEY_DEVICE_NAME_PREFERENCE -> {
                    deviceName = DeviceHelper.getDeviceName(context)
                }
                ThemeUtil.KEY_APP_THEME -> {
                    themeValue = sharedPreferences.getString(
                        ThemeUtil.KEY_APP_THEME,
                        ThemeUtil.DEFAULT_MODE
                    ) ?: ThemeUtil.DEFAULT_MODE
                }
                SettingsKeys.KEY_BLUETOOTH_ENABLED -> {
                    bluetoothEnabled = sharedPreferences.getBoolean(SettingsKeys.KEY_BLUETOOTH_ENABLED, false)
                }
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val customDevicesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        customDevicesCount = CustomDevicesActivity.getCustomDeviceList(context).size
    }

    val trustedNetworksLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        BackgroundService.ForceRefreshConnections(context)
    }

    val bluetoothPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            results[Manifest.permission.BLUETOOTH_CONNECT] == true &&
            results[Manifest.permission.BLUETOOTH_SCAN] == true
        ) {
            preferences.edit { putBoolean(SettingsKeys.KEY_BLUETOOTH_ENABLED, true) }
            BackendRefreshHelper.refresh(context)
        }
    }

    val exportLogsLauncher = rememberLauncherForActivityResult(
        CreateFileResultContract()
    ) { uri ->
        val output = uri?.let { context.contentResolver.openOutputStream(it) } ?: return@rememberLauncherForActivityResult
        coroutineScope.launch(Dispatchers.IO) {
            val process = Runtime.getRuntime().exec(arrayOf("logcat", "-d"))
            process.inputStream.reader(Charsets.UTF_8).use { reader ->
                output.writer(Charsets.UTF_8).use { writer ->
                    writer.write("Override Connect ${BuildConfig.VERSION_NAME}\n")
                    writer.write("Android ${Build.VERSION.RELEASE} (${Build.MANUFACTURER} ${Build.MODEL})\n")
                    reader.copyTo(writer)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.settings),
                navIcon = Icons.Default.Menu,
                navIconDescription = stringResource(R.string.open),
                navIconOnClick = onOpenDrawer,
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    PreferenceCategory(title = stringResource(R.string.settings))
                    PreferenceRow(
                        title = stringResource(R.string.settings_rename),
                        summary = deviceName,
                        onClick = { showRenameDialog = true },
                    )
                    PreferenceRow(
                        title = stringResource(R.string.theme_dialog_title),
                        summary = themeLabel(context, themeValue),
                        onClick = { showThemeDialog = true },
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        PreferenceRow(
                            title = stringResource(R.string.setting_persistent_notification_oreo),
                            summary = stringResource(R.string.setting_persistent_notification_description),
                            onClick = {
                                val intent = Intent().apply {
                                    action = "android.settings.APP_NOTIFICATION_SETTINGS"
                                    putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
                                }
                                context.startActivity(intent)
                            },
                        )
                    } else {
                        SwitchPreferenceRow(
                            title = stringResource(R.string.setting_persistent_notification),
                            checked = persistentNotificationEnabled,
                            onCheckedChange = { checked ->
                                persistentNotificationEnabled = checked
                                NotificationHelper.setPersistentNotificationEnabled(context, checked)
                                BackgroundService.instance?.changePersistentNotificationVisibility(checked)
                            },
                        )
                    }
                    PreferenceRow(
                        title = stringResource(R.string.trusted_networks),
                        summary = stringResource(R.string.trusted_networks_desc),
                        onClick = {
                            trustedNetworksLauncher.launch(
                                Intent(context, TrustedNetworksActivity::class.java)
                            )
                        },
                    )
                    PreferenceRow(
                        title = stringResource(R.string.custom_device_list),
                        summary = stringResource(
                            R.string.custom_devices_settings_summary,
                            customDevicesCount
                        ),
                        onClick = {
                            customDevicesLauncher.launch(
                                Intent(context, CustomDevicesActivity::class.java)
                            )
                        },
                    )
                    SwitchPreferenceRow(
                        title = stringResource(R.string.enable_bluetooth),
                        checked = bluetoothEnabled,
                        onCheckedChange = { newValue ->
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && newValue) {
                                val permissions = arrayOf(
                                    Manifest.permission.BLUETOOTH_CONNECT,
                                    Manifest.permission.BLUETOOTH_SCAN
                                )
                                val permissionsGranted = permissions.all {
                                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                                }
                                if (!permissionsGranted) {
                                    showBluetoothPermissionDialog = true
                                } else {
                                    preferences.edit { putBoolean(SettingsKeys.KEY_BLUETOOTH_ENABLED, true) }
                                    BackendRefreshHelper.refresh(context)
                                }
                            } else {
                                preferences.edit { putBoolean(SettingsKeys.KEY_BLUETOOTH_ENABLED, newValue) }
                                BackendRefreshHelper.refresh(context)
                            }
                        },
                    )
                    PreferenceRow(
                        title = stringResource(R.string.settings_export_logs),
                        summary = stringResource(R.string.settings_export_logs_text),
                        onClick = {
                            try {
                                exportLogsLauncher.launch(
                                    CreateFileParams("text/plain", "kdeconnect-log.txt")
                                )
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, R.string.no_file_browser, Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                    PreferenceCategory(title = stringResource(R.string.settings_more_settings_title))
                    PreferenceRow(
                        title = stringResource(R.string.settings_more_settings_title),
                        summary = stringResource(R.string.settings_more_settings_text),
                        enabled = false,
                    )
                    HorizontalDivider(modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
    }

    if (showRenameDialog) {
        var renameText by remember(showRenameDialog) { mutableStateOf(deviceName) }
        var invalid by remember(showRenameDialog) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(stringResource(R.string.device_rename_title)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { input ->
                        renameText = DeviceHelper.filterInvalidCharactersFromDeviceName(input)
                            .take(DeviceHelper.MAX_DEVICE_NAME_LENGTH)
                        invalid = false
                    },
                    label = { Text(stringResource(R.string.settings_rename)) },
                    isError = invalid,
                    supportingText = if (invalid) {
                        { Text(stringResource(R.string.invalid_device_name)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameText.isBlank()) {
                        invalid = true
                    } else {
                        DeviceHelper.setDeviceName(context, renameText)
                        showRenameDialog = false
                    }
                }) {
                    Text(stringResource(R.string.device_rename_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showThemeDialog) {
        val labels = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            stringArrayResource(R.array.theme_list_v28)
        } else {
            stringArrayResource(R.array.theme_list)
        }
        val values = stringArrayResource(R.array.theme_list_values)
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.theme_dialog_title)) },
            text = {
                Column {
                    values.forEachIndexed { index, value ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    preferences.edit { putString(ThemeUtil.KEY_APP_THEME, value) }
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = value == themeValue,
                                onClick = {
                                    preferences.edit { putString(ThemeUtil.KEY_APP_THEME, value) }
                                    showThemeDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = labels.getOrElse(index) { value })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showBluetoothPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showBluetoothPermissionDialog = false },
            title = { Text(stringResource(R.string.location_permission_needed_title)) },
            text = { Text(stringResource(R.string.bluetooth_permission_needed_desc)) },
            confirmButton = {
                TextButton(onClick = {
                    showBluetoothPermissionDialog = false
                    bluetoothPermissionsLauncher.launch(
                        arrayOf(
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN
                        )
                    )
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBluetoothPermissionDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

private fun themeLabel(context: Context, value: String): String {
    val labels = context.resources.getStringArray(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) R.array.theme_list_v28 else R.array.theme_list
    )
    val values = context.resources.getStringArray(R.array.theme_list_values)
    val index = values.indexOf(value)
    return if (index in labels.indices) labels[index] else value
}

private object BackendRefreshHelper {
    fun refresh(context: Context) {
        BackgroundService.ForceRefreshConnections(context)
    }
}
