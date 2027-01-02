/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingGroups
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.settingGroupsOf

/** The settings of a plugin inside something else, such as a sheet of its screen. */
@Composable
fun PluginSettingsPanel(
    viewModel: PluginSettingsViewModel,
    pluginKey: String,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val values = state.settings?.values ?: return
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = SpacingTokens.md),
    ) {
        SettingGroups(
            groups = settingGroupsOf(pluginKey),
            values = values,
            onChange = { viewModel.onAction(PluginSettingsAction.Change(it)) },
        )
    }
}
