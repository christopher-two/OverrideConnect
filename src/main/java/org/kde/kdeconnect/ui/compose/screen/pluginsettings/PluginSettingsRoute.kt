/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import org.kde.kdeconnect.ui.compose.KdeMenuItem
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.DeviceStats
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.PluginFactory
import org.kde.kdeconnect.plugins.clipboard.ClipboardPlugin
import org.kde.kdeconnect.plugins.contacts.ContactsPlugin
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
import org.kde.kdeconnect.ui.compose.KdeOverflowMenu
import org.kde.kdeconnect.ui.compose.KdeSwitch
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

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

private val knownPluginSections: List<Pair<Int, List<String>>> = listOf(
    R.string.plugins_section_control to listOf(
        MousePadPlugin::class.java.simpleName,
        MprisPlugin::class.java.simpleName,
        RunCommandPlugin::class.java.simpleName,
        PresenterPlugin::class.java.simpleName,
    ),
    R.string.plugins_section_sync to listOf(
        NotificationsPlugin::class.java.simpleName,
        ClipboardPlugin::class.java.simpleName,
        SharePlugin::class.java.simpleName,
        ContactsPlugin::class.java.simpleName,
    ),
    R.string.plugins_section_reach to listOf(
        FindMyPhonePlugin::class.java.simpleName,
        SftpPlugin::class.java.simpleName,
        RemoteKeyboardIMEPlugin::class.java.simpleName,
    ),
)

/** Groups the device's plugins into the mockup sections; every plugin not listed above goes to "Other". */
private fun groupPluginKeys(pluginKeys: List<String>): List<Pair<Int, List<String>>> {
    val available = pluginKeys.toSet()
    val used = HashSet<String>()
    val known = knownPluginSections.map { (titleRes, keys) ->
        val present = keys.filter { it in available }
        used.addAll(present)
        titleRes to present
    }.filter { it.second.isNotEmpty() }
    val other = pluginKeys.filter { it !in used }
    return if (other.isEmpty()) known else known + (R.string.plugins_section_other to other)
}

private fun pluginIcon(pluginKey: String): ImageVector = when (pluginKey) {
    MousePadPlugin::class.java.simpleName -> AppIcons.TouchApp
    MprisPlugin::class.java.simpleName -> AppIcons.MusicNote
    RunCommandPlugin::class.java.simpleName -> AppIcons.Terminal
    PresenterPlugin::class.java.simpleName -> AppIcons.Slideshow
    NotificationsPlugin::class.java.simpleName -> AppIcons.Notifications
    ClipboardPlugin::class.java.simpleName -> AppIcons.ContentPaste
    SharePlugin::class.java.simpleName -> AppIcons.Upload
    ContactsPlugin::class.java.simpleName -> AppIcons.Contacts
    FindMyPhonePlugin::class.java.simpleName -> AppIcons.Radar
    SftpPlugin::class.java.simpleName -> AppIcons.Folder
    RemoteKeyboardIMEPlugin::class.java.simpleName -> AppIcons.Keyboard
    "BatteryPlugin" -> AppIcons.BatteryFull
    "PingPlugin" -> AppIcons.Lan
    "ConnectivityReportPlugin" -> AppIcons.SignalCellularAlt
    "FindRemoteDevicePlugin" -> AppIcons.PhonelinkRing
    "InputDevicesReceiverPlugin" -> AppIcons.Devices
    "MouseReceiverPlugin" -> AppIcons.Mouse
    "DigitizerPlugin" -> AppIcons.Draw
    "SMSPlugin" -> AppIcons.Sms
    "TelephonyPlugin" -> AppIcons.Call
    "MprisReceiverPlugin" -> AppIcons.Headphones
    "RemoteKeyboardPlugin" -> AppIcons.KeyboardAlt
    "ReceiveNotificationsPlugin" -> AppIcons.NotificationsActive
    else -> AppIcons.Extension
}

/** Short mockup subtitles; other plugins fall back to their own description. */
@Composable
private fun pluginSubtitle(pluginKey: String, fallback: String): String = when (pluginKey) {
    MousePadPlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_mousepad)
    MprisPlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_mpris)
    NotificationsPlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_notifications)
    SharePlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_share)
    FindMyPhonePlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_findmyphone)
    SftpPlugin::class.java.simpleName -> stringResource(R.string.plugin_sub_sftp)
    else -> fallback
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
    val sections = remember(pluginKeys) { groupPluginKeys(pluginKeys) }
    val isPaired = device.isPaired

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.plugins_title),
                subTitle = stringResource(R.string.plugins_subtitle, device.name),
                navIcon = AppIcons.ArrowBack,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                sections.forEach { (titleRes, keys) ->
                    item(key = "section_$titleRes") {
                        PreferenceCategory(title = stringResource(titleRes))
                    }
                    itemsIndexed(items = keys, key = { _, key -> key }) { index, key ->
                        val info = PluginFactory.getPluginInfo(key)
                        val enabled = device.isPluginEnabled(key)
                        val canOpenSettings = enabled && info.hasSettings && isReachable && isPaired
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(segmentShape(index, keys.size)),
                        ) {
                            PreferenceRow(
                                title = info.displayName,
                                summary = pluginSubtitle(key, info.description),
                                icon = pluginIcon(key),
                                onClick = {
                                    if (canOpenSettings) {
                                        onOpenPlugin(key)
                                    } else {
                                        onTogglePlugin(key, !enabled)
                                    }
                                },
                                trailing = {
                                    KdeSwitch(
                                        checked = enabled,
                                        onCheckedChange = { checked ->
                                            onTogglePlugin(key, checked)
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Title shown in the top bar of a plugin's own settings screen. */
private fun pluginDetailTitle(plugin: Plugin?, pluginKey: String, touchpadTitle: String): String = when (pluginKey) {
    MousePadPlugin::class.java.simpleName -> touchpadTitle
    else -> plugin?.displayName ?: PluginFactory.getPluginInfo(pluginKey).displayName
}

@Composable
private fun PluginSettingsDetailScreen(
    plugin: Plugin?,
    pluginKey: String,
    onBack: () -> Unit,
    onShowStats: () -> Unit,
) {
    val title = pluginDetailTitle(plugin, pluginKey, stringResource(R.string.plugin_touchpad_title))
    val subtitle = when (pluginKey) {
        MousePadPlugin::class.java.simpleName -> stringResource(R.string.mousepad_plugin_subtitle)
        NotificationsPlugin::class.java.simpleName -> stringResource(R.string.notifications_plugin_subtitle)
        else -> null
    }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = title,
                subTitle = subtitle,
                navIcon = AppIcons.ArrowBack,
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
    KdeOverflowMenu(
        items = listOf(KdeMenuItem(stringResource(R.string.plugin_stats), onClick = onShowStats)),
    )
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
