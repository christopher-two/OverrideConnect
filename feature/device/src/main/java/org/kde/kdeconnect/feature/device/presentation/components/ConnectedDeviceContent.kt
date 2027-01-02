/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.window.safeDrawingBottomPadding
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.PluginTool
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin

/** What can be done with a device that is paired and within reach. */
@Composable
internal fun ConnectedDeviceContent(
    device: DeviceDetails,
    tools: List<PluginTool>,
    onOpenPlayer: () -> Unit,
    onTogglePlayback: () -> Unit,
    onRunTool: (toolId: String) -> Unit,
    onExplainPermission: (RestrictedPlugin) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPermissionsSheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = SpacingTokens.md,
                end = SpacingTokens.md,
                top = SpacingTokens.sm,
                // So that the last item can scroll above the floating toolbar
                bottom = safeDrawingBottomPadding().calculateBottomPadding() + 96.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DeviceStatusChips(networkTypes = device.networkTypes, battery = device.battery)
        if (device.nowPlaying != null) {
            NowPlayingCard(
                nowPlaying = device.nowPlaying,
                transitionId = device.id,
                onClick = onOpenPlayer,
                onTogglePlayback = onTogglePlayback,
            )
        }
        ToolGrid(
            tools = tools,
            onToolClick = { tool ->
                // The player opens inside this activity, so that it can grow out of what was tapped
                if (tool.pluginKey == PluginKeys.MPRIS) onOpenPlayer() else onRunTool(tool.id)
            },
        )
        if (device.restrictedPlugins.isNotEmpty()) {
            RestrictedPluginsCard(
                plugins = device.restrictedPlugins,
                onClick = { isPermissionsSheetVisible = true },
            )
        }
    }

    if (isPermissionsSheetVisible) {
        RestrictedPluginsSheet(
            plugins = device.restrictedPlugins,
            onPluginClick = { plugin ->
                isPermissionsSheetVisible = false
                onExplainPermission(plugin)
            },
            onDismiss = { isPermissionsSheetVisible = false },
        )
    }
}
