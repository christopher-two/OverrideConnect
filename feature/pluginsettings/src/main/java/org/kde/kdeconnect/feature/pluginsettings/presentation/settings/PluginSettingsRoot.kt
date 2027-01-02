/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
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
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.core.ui.components.PluginStatsDialog
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.presentation.PluginSettingsViewModels
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingGroups
import org.kde.kdeconnect.feature.pluginsettings.presentation.findmyphone.FindMyPhoneSettingsScreen
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.settingGroupsOf
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.NotificationAppsRoot
import org.kde.kdeconnect.feature.pluginsettings.presentation.share.ShareSettingsScreen
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsRoot
import org.kde.kdeconnect.feature.pluginsettings.presentation.touchpad.TouchpadSettingsScreen

@Composable
fun PluginSettingsRoot(
    deviceId: String,
    pluginKey: String,
    paddingValues: PaddingValues,
    snackbarHostState: SnackbarHostState,
    onClose: () -> Unit,
    viewModels: PluginSettingsViewModels,
) {
    val viewModel = viewModels.settings(deviceId, pluginKey)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                PluginSettingsEvent.Close -> currentOnClose()
            }
        }
    }

    val settings = state.settings
    val title = if (pluginKey == PluginKeys.MOUSEPAD) {
        stringResource(R.string.plugin_touchpad_title)
    } else {
        settings?.pluginName
    }
    val subtitle = subtitleResOf(pluginKey)?.let { stringResource(it) }
    val statsLabel = stringResource(UiR.string.plugin_stats)
    ScreenChromeEffect(
        remember(title, subtitle, statsLabel, viewModel) {
            ScreenChrome(
                title = title,
                subtitle = subtitle,
                actions = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) {
                    listOf(ScreenAction(statsLabel) { viewModel.onAction(PluginSettingsAction.ShowStats) })
                } else {
                    emptyList()
                },
            )
        }
    )

    val values = settings?.values
    if (values != null) {
        val onChange: (SettingChange) -> Unit = { viewModel.onAction(PluginSettingsAction.Change(it)) }
        when (pluginKey) {
            PluginKeys.NOTIFICATIONS -> NotificationAppsRoot(
                viewModel = viewModels.notificationApps(),
                header = { SettingGroups(settingGroupsOf(pluginKey), values, onChange) },
                paddingValues = paddingValues,
            )
            PluginKeys.SFTP -> StorageLocationsRoot(
                viewModel = viewModels.storageLocations(deviceId),
                paddingValues = paddingValues,
            )
            PluginKeys.MOUSEPAD -> TouchpadSettingsScreen(values, onChange, paddingValues)
            PluginKeys.FIND_MY_PHONE -> FindMyPhoneSettingsScreen(values, onChange, snackbarHostState, paddingValues)
            PluginKeys.SHARE -> ShareSettingsScreen(values, onChange, paddingValues)
            else -> PluginSettingsScreen(settingGroupsOf(pluginKey), values, onChange, paddingValues)
        }
    } else if (settings != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.plugin_settings_with_name, settings.pluginName),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    state.stats?.let { stats ->
        PluginStatsDialog(stats = stats, onDismiss = { viewModel.onAction(PluginSettingsAction.HideStats) })
    }
}

@StringRes
private fun subtitleResOf(pluginKey: String): Int? = when (pluginKey) {
    PluginKeys.MOUSEPAD -> R.string.mousepad_plugin_subtitle
    PluginKeys.NOTIFICATIONS -> R.string.notifications_plugin_subtitle
    else -> null
}
