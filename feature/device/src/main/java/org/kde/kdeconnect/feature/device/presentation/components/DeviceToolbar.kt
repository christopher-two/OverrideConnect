/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.feature.device.domain.model.PluginTool

/** What is at hand in the connected device without opening its menu, floating over the content. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DeviceToolbar(
    quickActions: List<PluginTool>,
    onRunTool: (toolId: String) -> Unit,
    onOpenPluginList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = SpacingTokens.md),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceBright,
        ),
    ) {
        quickActions.forEach { action ->
            ToolbarButton(icon = action.icon, label = action.name, onClick = { onRunTool(action.id) })
        }
        ToolbarButton(
            icon = AppIcons.Settings,
            label = stringResource(R.string.device_menu_plugins),
            onClick = onOpenPluginList,
        )
    }
}

@Composable
private fun ToolbarButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(52.dp),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(imageVector = icon, contentDescription = label)
    }
}

@KdePortraitThemePreviews
@Composable
private fun DeviceToolbarPreview() {
    KdeTheme {
        DeviceToolbar(
            quickActions = listOf(PluginTool("1", PluginKeys.PING, "Send ping")),
            onRunTool = {},
            onOpenPluginList = {},
        )
    }
}
