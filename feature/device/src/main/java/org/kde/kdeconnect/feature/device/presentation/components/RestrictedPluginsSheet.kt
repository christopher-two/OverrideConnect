/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.device.R
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RestrictedPluginsSheet(
    plugins: List<RestrictedPlugin>,
    onPluginClick: (RestrictedPlugin) -> Unit,
    onDismiss: () -> Unit,
) {
    val (optional, required) = plugins.partition { it.isOptional }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        shape = ShapeTokens.sheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SpacingTokens.lg),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            Text(
                text = stringResource(R.string.device_allow_more_features),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = SpacingTokens.md),
            )
            PluginGroup(
                title = stringResource(R.string.plugins_need_permission),
                plugins = required,
                onPluginClick = onPluginClick,
            )
            PluginGroup(
                title = stringResource(R.string.plugins_need_optional_permission),
                plugins = optional,
                onPluginClick = onPluginClick,
            )
        }
    }
}

@Composable
private fun PluginGroup(
    title: String,
    plugins: List<RestrictedPlugin>,
    onPluginClick: (RestrictedPlugin) -> Unit,
) {
    if (plugins.isEmpty()) return
    PreferenceCategory(title = title)
    KdeGroup {
        plugins.forEach { plugin ->
            PreferenceRow(title = plugin.name, onClick = { onPluginClick(plugin) })
        }
    }
}
