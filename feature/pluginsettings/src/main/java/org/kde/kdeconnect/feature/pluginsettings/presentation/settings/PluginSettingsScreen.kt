/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingGroups
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingsColumn
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingGroup
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.settingGroupsOf

/** The settings of a plugin that only needs rows. */
@Composable
internal fun PluginSettingsScreen(
    groups: List<SettingGroup>,
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
    paddingValues: PaddingValues,
) {
    SettingsColumn(paddingValues) {
        SettingGroups(groups, values, onChange)
    }
}

@KdeThemePreviews
@Composable
private fun PluginSettingsScreenPreview() {
    KdeTheme {
        PluginSettingsScreen(
            groups = settingGroupsOf(PluginKeys.PRESENTER),
            values = SettingValues(
                switches = mapOf(SwitchSetting.PresenterVolumeKeys to true),
                numbers = mapOf(NumberSetting.PresenterSensitivity to 50),
            ),
            onChange = {},
            paddingValues = PaddingValues(),
        )
    }
}
