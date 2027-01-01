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
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.abs
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.helpers.CreateFileParams
import org.kde.kdeconnect.helpers.CreateFileResultContract
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.helpers.NotificationHelper
import org.kde.kdeconnect.helpers.TrustedNetworkHelper
import org.kde.kdeconnect.ui.CustomDevicesActivity
import org.kde.kdeconnect.ui.SettingsKeys
import org.kde.kdeconnect.ui.ThemeUtil
import org.kde.kdeconnect.ui.TrustedNetworksActivity
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.KdeToggleGroup
import org.kde.kdeconnect.ui.compose.KdeRowIcon
import org.kde.kdeconnect.ui.compose.preferences.ListPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect_tp.BuildConfig
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences

@Composable
fun SettingsRoute() {
    val context = LocalContext.current
    val preferences = remember(context) {
        DefaultPreferences.get(context)
    }
    val coroutineScope = rememberCoroutineScope()

    var deviceName by remember { mutableStateOf(DeviceHelper.getDeviceName(context)) }
    var themeValue by remember {
        mutableStateOf(preferences.getString(ThemeUtil.KEY_APP_THEME, ThemeUtil.DEFAULT_MODE) ?: ThemeUtil.DEFAULT_MODE)
    }
    var colorSourceValue by remember {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_COLOR_SOURCE, ThemeUtil.DEFAULT_COLOR_SOURCE)
                ?: ThemeUtil.DEFAULT_COLOR_SOURCE
        )
    }
    var seedColorValue by remember {
        mutableIntStateOf(preferences.getInt(ThemeUtil.KEY_SEED_COLOR, ThemeUtil.DEFAULT_SEED_COLOR))
    }
    var paletteStyleValue by remember {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_PALETTE_STYLE, ThemeUtil.DEFAULT_PALETTE_STYLE)
                ?: ThemeUtil.DEFAULT_PALETTE_STYLE
        )
    }
    var contrastValue by remember {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_CONTRAST, ThemeUtil.DEFAULT_CONTRAST) ?: ThemeUtil.DEFAULT_CONTRAST
        )
    }
    var specValue by remember {
        mutableStateOf(
            preferences.getString(ThemeUtil.KEY_SPEC_VERSION, ThemeUtil.DEFAULT_SPEC_VERSION)
                ?: ThemeUtil.DEFAULT_SPEC_VERSION
        )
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
                ThemeUtil.KEY_COLOR_SOURCE -> {
                    colorSourceValue = sharedPreferences.getString(
                        ThemeUtil.KEY_COLOR_SOURCE,
                        ThemeUtil.DEFAULT_COLOR_SOURCE
                    ) ?: ThemeUtil.DEFAULT_COLOR_SOURCE
                }
                ThemeUtil.KEY_SEED_COLOR -> {
                    seedColorValue = sharedPreferences.getInt(ThemeUtil.KEY_SEED_COLOR, ThemeUtil.DEFAULT_SEED_COLOR)
                }
                ThemeUtil.KEY_PALETTE_STYLE -> {
                    paletteStyleValue = sharedPreferences.getString(
                        ThemeUtil.KEY_PALETTE_STYLE,
                        ThemeUtil.DEFAULT_PALETTE_STYLE
                    ) ?: ThemeUtil.DEFAULT_PALETTE_STYLE
                }
                ThemeUtil.KEY_CONTRAST -> {
                    contrastValue = sharedPreferences.getString(
                        ThemeUtil.KEY_CONTRAST,
                        ThemeUtil.DEFAULT_CONTRAST
                    ) ?: ThemeUtil.DEFAULT_CONTRAST
                }
                ThemeUtil.KEY_SPEC_VERSION -> {
                    specValue = sharedPreferences.getString(
                        ThemeUtil.KEY_SPEC_VERSION,
                        ThemeUtil.DEFAULT_SPEC_VERSION
                    ) ?: ThemeUtil.DEFAULT_SPEC_VERSION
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

    val themeLabels = listOf(
        stringResource(R.string.theme_label_auto),
        stringResource(R.string.theme_label_light),
        stringResource(R.string.theme_label_dark),
        stringResource(R.string.theme_label_black),
    )
    val themeValues = stringArrayResource(R.array.theme_list_values).toList()

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.settings),
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Extra bottom space so the last group clears the floating bottom toolbar.
                contentPadding = PaddingValues(top = 0.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    PreferenceCategory(title = stringResource(R.string.settings_this_phone_section))
                    KdeGroup {
                        PreferenceRow(
                            title = stringResource(R.string.settings_rename),
                            summary = deviceName,
                            icon = AppIcons.PhoneAndroid,
                            actionIcon = AppIcons.Edit,
                            onClick = { showRenameDialog = true },
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceBright, RoundedCornerShape(8.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.theme_dialog_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            KdeToggleGroup(
                                options = themeLabels,
                                selectedIndex = themeValues.indexOf(themeValue),
                                onSelect = { index ->
                                    themeValues.getOrNull(index)?.let { value ->
                                        preferences.edit { putString(ThemeUtil.KEY_APP_THEME, value) }
                                    }
                                },
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            PreferenceRow(
                                title = stringResource(R.string.setting_persistent_notification_oreo),
                                summary = stringResource(R.string.setting_persistent_notification_description),
                                icon = AppIcons.NotificationsActive,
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
                                icon = AppIcons.NotificationsActive,
                                onCheckedChange = { checked ->
                                    persistentNotificationEnabled = checked
                                    NotificationHelper.setPersistentNotificationEnabled(context, checked)
                                    BackgroundService.instance?.changePersistentNotificationVisibility(checked)
                                },
                            )
                        }
                    }
                }
                item {
                    val swatchNames = listOf(
                        stringResource(R.string.theme_seed_kde_blue),
                        stringResource(R.string.theme_seed_purple),
                        stringResource(R.string.theme_seed_blue),
                        stringResource(R.string.theme_seed_teal),
                        stringResource(R.string.theme_seed_green),
                        stringResource(R.string.theme_seed_orange),
                        stringResource(R.string.theme_seed_red),
                        stringResource(R.string.theme_seed_pink),
                        stringResource(R.string.theme_seed_indigo),
                        stringResource(R.string.theme_seed_brown),
                    )
                    val paletteStyleLabels = stringArrayResource(R.array.theme_palette_style_list).toList()
                    val paletteStyleValues = stringArrayResource(R.array.theme_palette_style_list_values).toList()
                    val contrastLabels = stringArrayResource(R.array.theme_contrast_list).toList()
                    val contrastValues = stringArrayResource(R.array.theme_contrast_list_values).toList()
                    val isCustomSource = colorSourceValue != ThemeUtil.SOURCE_WALLPAPER ||
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    val colorSourceOptions = listOf(
                        stringResource(R.string.theme_color_source_wallpaper),
                        stringResource(R.string.theme_color_source_custom),
                    )
                    val specLabels = listOf(
                        stringResource(R.string.theme_spec_2021),
                        stringResource(R.string.theme_spec_2025),
                    )

                    PreferenceCategory(title = stringResource(R.string.theme_appearance_title))
                    KdeGroup {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceBright, RoundedCornerShape(8.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    KdeRowIcon(icon = AppIcons.Palette)
                                    Text(
                                        text = stringResource(R.string.theme_color_source_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                KdeToggleGroup(
                                    options = colorSourceOptions,
                                    selectedIndex = if (isCustomSource) 1 else 0,
                                    onSelect = { index ->
                                        val value = if (index == 0) ThemeUtil.SOURCE_WALLPAPER else ThemeUtil.SOURCE_CUSTOM
                                        preferences.edit { putString(ThemeUtil.KEY_COLOR_SOURCE, value) }
                                    },
                                )
                            }
                        }
                        if (isCustomSource) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceBright, RoundedCornerShape(8.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    KdeRowIcon(icon = AppIcons.Colorize)
                                    Text(
                                        text = stringResource(R.string.theme_seed_color_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ThemeUtil.SEED_COLORS.forEachIndexed { index, argb ->
                                        val swatch = Color(argb)
                                        val selected = argb == seedColorValue
                                        val name = swatchNames.getOrElse(index) { "" }
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .selectable(
                                                    selected = selected,
                                                    onClick = {
                                                        preferences.edit { putInt(ThemeUtil.KEY_SEED_COLOR, argb) }
                                                    },
                                                    role = Role.RadioButton,
                                                )
                                                .semantics { contentDescription = name },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = AppIcons.Check,
                                                        contentDescription = null,
                                                        tint = contrastingTint(
                                                            swatch,
                                                            listOf(
                                                                MaterialTheme.colorScheme.scrim,
                                                                MaterialTheme.colorScheme.surface,
                                                                MaterialTheme.colorScheme.onSurface,
                                                            ),
                                                        ),
                                                        modifier = Modifier.size(24.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            ListPreferenceRow(
                                title = stringResource(R.string.theme_palette_style_title),
                                entries = paletteStyleLabels,
                                values = paletteStyleValues,
                                value = paletteStyleValue,
                                icon = AppIcons.Tune,
                                onValueChange = { value ->
                                    preferences.edit { putString(ThemeUtil.KEY_PALETTE_STYLE, value) }
                                },
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceBright, RoundedCornerShape(8.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    KdeRowIcon(icon = AppIcons.Contrast)
                                    Text(
                                        text = stringResource(R.string.theme_contrast_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                KdeToggleGroup(
                                    options = contrastLabels,
                                    selectedIndex = contrastValues.indexOf(contrastValue),
                                    onSelect = { index ->
                                        contrastValues.getOrNull(index)?.let { value ->
                                            preferences.edit { putString(ThemeUtil.KEY_CONTRAST, value) }
                                        }
                                    },
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceBright, RoundedCornerShape(8.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    KdeRowIcon(icon = AppIcons.Layers)
                                    Text(
                                        text = stringResource(R.string.theme_spec_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                KdeToggleGroup(
                                    options = specLabels,
                                    selectedIndex = if (specValue == ThemeUtil.SPEC_2021) 0 else 1,
                                    onSelect = { index ->
                                        val value = if (index == 0) ThemeUtil.SPEC_2021 else ThemeUtil.SPEC_2025
                                        preferences.edit { putString(ThemeUtil.KEY_SPEC_VERSION, value) }
                                    },
                                )
                            }
                        }
                    }
                }
                item {
                    PreferenceCategory(title = stringResource(R.string.settings_connection_section))
                    KdeGroup {
                        PreferenceRow(
                            title = stringResource(R.string.trusted_networks),
                            summary = if (TrustedNetworkHelper(context.applicationContext).allNetworksAllowed) {
                                stringResource(R.string.trusted_networks_summary_all)
                            } else {
                                stringResource(R.string.trusted_networks_summary_some)
                            },
                            icon = AppIcons.Wifi,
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
                            icon = AppIcons.Add,
                            onClick = {
                                customDevicesLauncher.launch(
                                    Intent(context, CustomDevicesActivity::class.java)
                                )
                            },
                        )
                        SwitchPreferenceRow(
                            title = stringResource(R.string.enable_bluetooth),
                            checked = bluetoothEnabled,
                            icon = AppIcons.Bluetooth,
                            summary = stringResource(R.string.bluetooth_beta_summary),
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
                    }
                }
                item {
                    PreferenceCategory(title = stringResource(R.string.settings_help_section))
                    KdeGroup {
                        PreferenceRow(
                            title = stringResource(R.string.settings_export_logs),
                            summary = stringResource(R.string.settings_export_logs_text),
                            icon = AppIcons.Description,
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
                    }
                    Text(
                        text = stringResource(R.string.settings_per_device_footer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    )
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
                TextField(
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

/** Picks, from theme colors only, the candidate with the most luminance contrast against [background]. */
private fun contrastingTint(background: Color, candidates: List<Color>): Color =
    candidates.maxBy { abs(it.luminance() - background.luminance()) }

private object BackendRefreshHelper {
    fun refresh(context: Context) {
        BackgroundService.ForceRefreshConnections(context)
    }
}
