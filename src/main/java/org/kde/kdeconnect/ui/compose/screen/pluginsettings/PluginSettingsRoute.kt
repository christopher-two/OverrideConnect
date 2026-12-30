/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.DeviceStats
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.PluginFactory
import org.kde.kdeconnect.plugins.clipboard.ClipboardPlugin
import org.kde.kdeconnect.plugins.digitizer.DigitizerPlugin
import org.kde.kdeconnect.plugins.findmyphone.FindMyPhonePlugin
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.notifications.NotificationsPlugin
import org.kde.kdeconnect.plugins.presenter.PresenterPlugin
import org.kde.kdeconnect.plugins.remotekeyboardime.RemoteKeyboardIMEPlugin
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin
import org.kde.kdeconnect.plugins.sftp.SftpPlugin
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.plugins.sms.SMSPlugin
import org.kde.kdeconnect.plugins.telephony.TelephonyPlugin
import org.kde.kdeconnect.ui.compose.KdeDropdownMenuItem
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect_tp.R

@Composable
fun PluginSettingsRoute(
    deviceId: String,
    initialPluginKey: String?,
    onFinish: () -> Unit,
) {
    val device = remember(deviceId) { KdeConnect.getInstance().getDevice(deviceId) }
    if (device == null) {
        LaunchedEffect(deviceId) { onFinish() }
        return
    }

    var selectedPluginKey by rememberSaveable { mutableStateOf(initialPluginKey) }
    var openedFromList by rememberSaveable { mutableStateOf(false) }
    var refreshState by remember { mutableIntStateOf(0) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val requestRefresh: () -> Unit = {
        mainHandler.post { refreshState++ }
    }
    val isReachable by device.isReachableFlow.collectAsStateWithLifecycle()

    val pluginsChangedListener = remember(device) {
        Device.PluginsChangedListener { requestRefresh() }
    }
    DisposableEffect(device) {
        device.addPluginsChangedListener(pluginsChangedListener)
        onDispose {
            device.removePluginsChangedListener(pluginsChangedListener)
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    val refreshKey = refreshState
    var showStatsDialog by remember { mutableStateOf(false) }

    val pluginKey = selectedPluginKey
    if (pluginKey == null) {
        PluginSettingsListScreen(
            device = device,
            deviceId = deviceId,
            isReachable = isReachable,
            refreshKey = refreshKey,
            onBack = onFinish,
            onOpenPlugin = { key ->
                selectedPluginKey = key
                openedFromList = true
            },
            onTogglePlugin = { key, enabled ->
                device.setPluginEnabled(key, enabled)
                requestRefresh()
            },
            onShowStats = { showStatsDialog = true },
        )
    } else {
        val plugin = remember(pluginKey, refreshKey) {
            device.getPluginIncludingWithoutPermissions(pluginKey)
        }
        PluginSettingsDetailScreen(
            plugin = plugin,
            pluginKey = pluginKey,
            onBack = {
                if (openedFromList) {
                    selectedPluginKey = null
                    openedFromList = false
                } else {
                    onFinish()
                }
            },
            onShowStats = { showStatsDialog = true },
        )
    }

    if (showStatsDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        val stats = remember(deviceId, showStatsDialog) {
            DeviceStats.getStatsForDevice(deviceId)
        }
        AlertDialog(
            onDismissRequest = { showStatsDialog = false },
            title = { Text(stringResource(R.string.plugin_stats)) },
            text = {
                SelectionContainer {
                    Text(text = stats)
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatsDialog = false }) {
                    Text(stringResource(R.string.ok))
                }
            },
        )
    }
}

@Composable
private fun PluginSettingsListScreen(
    device: Device,
    deviceId: String,
    isReachable: Boolean,
    refreshKey: Int,
    onBack: () -> Unit,
    onOpenPlugin: (String) -> Unit,
    onTogglePlugin: (String, Boolean) -> Unit,
    onShowStats: () -> Unit,
) {
    val pluginKeys = remember(refreshKey) {
        PluginFactory.sortPluginList(device.supportedPlugins)
    }
    val isPaired = device.isPaired

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.device_menu_plugins),
                navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navIconDescription = stringResource(R.string.navigate_up),
                navIconOnClick = onBack,
                actions = {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) {
                        PluginStatsMenu(onShowStats = onShowStats)
                    }
                },
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = pluginKeys, key = { it }) { key ->
                    val info = PluginFactory.getPluginInfo(key)
                    val enabled = device.isPluginEnabled(key)
                    val canOpenSettings = enabled && info.hasSettings && isReachable && isPaired
                    Column {
                        PreferenceRow(
                            title = info.displayName,
                            summary = info.description,
                            onClick = {
                                if (canOpenSettings) {
                                    onOpenPlugin(key)
                                } else {
                                    onTogglePlugin(key, !enabled)
                                }
                            },
                            trailing = {
                                Switch(
                                    checked = enabled,
                                    onCheckedChange = { checked ->
                                        onTogglePlugin(key, checked)
                                    },
                                )
                            },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun PluginSettingsDetailScreen(
    plugin: Plugin?,
    pluginKey: String,
    onBack: () -> Unit,
    onShowStats: () -> Unit,
) {
    val title = plugin?.displayName
        ?: PluginFactory.getPluginInfo(pluginKey).displayName

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.plugin_settings_with_name, title),
                navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navIconDescription = stringResource(R.string.navigate_up),
                navIconOnClick = onBack,
                actions = {
                    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) {
                        PluginStatsMenu(onShowStats = onShowStats)
                    }
                },
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (plugin == null) {
                Text(
                    text = stringResource(R.string.plugin_settings_with_name, title),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                PluginSettingsContent(plugin)
            }
        }
    }
}

@Composable
private fun PluginStatsMenu(onShowStats: () -> Unit) {
    KdeOverflowMenu { dismiss ->
        KdeDropdownMenuItem(
            text = stringResource(R.string.plugin_stats),
            onClick = {
                dismiss()
                onShowStats()
            },
        )
    }
}

@Composable
private fun PluginSettingsContent(plugin: Plugin) {
    when (plugin) {
        is ClipboardPlugin -> ClipboardPluginSettingsScreen(plugin)
        is PresenterPlugin -> PresenterPluginSettingsScreen(plugin)
        is RemoteKeyboardIMEPlugin -> RemoteKeyboardIMEPluginSettingsScreen(plugin)
        is DigitizerPlugin -> DigitizerPluginSettingsScreen(plugin)
        is MousePadPlugin -> MousePadPluginSettingsScreen(plugin)
        is MprisPlugin -> MprisPluginSettingsScreen(plugin)
        is RunCommandPlugin -> RunCommandPluginSettingsScreen(plugin)
        is NotificationsPlugin -> NotificationsPluginSettingsScreen(plugin)
        is SharePlugin -> SharePluginSettingsScreen(plugin)
        is FindMyPhonePlugin -> FindMyPhonePluginSettingsScreen(plugin)
        is SftpPlugin -> SftpPluginSettingsScreen(plugin)
        is SMSPlugin -> SmsPluginSettingsScreen(plugin)
        is TelephonyPlugin -> TelephonyPluginSettingsScreen(plugin)
        else -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.plugin_settings_with_name, plugin.displayName),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
