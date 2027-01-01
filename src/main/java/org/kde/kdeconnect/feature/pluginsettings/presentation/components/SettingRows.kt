/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.designsystem.components.preferences.EditTextPreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.ListPreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SliderPreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.feature.navigation.routes.titleRes
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingRow

/** Shows the settings of [rows] that are in [values]. It goes inside a group. */
@Composable
internal fun SettingRows(rows: List<SettingRow>, values: SettingValues, onChange: (SettingChange) -> Unit) {
    rows.filter { it.isIn(values) }.forEach { SettingRowItem(row = it, values = values, onChange = onChange) }
}

internal fun SettingRow.isIn(values: SettingValues): Boolean = when (this) {
    is SettingRow.Switch -> setting in values.switches
    is SettingRow.Slider -> setting in values.numbers
    is SettingRow.Choice -> setting in values.texts
    is SettingRow.Typed -> setting in values.texts
}

@Composable
private fun SettingRowItem(row: SettingRow, values: SettingValues, onChange: (SettingChange) -> Unit) {
    when (row) {
        is SettingRow.Switch -> {
            val isOn = values.isOn(row.setting)
            SwitchPreferenceRow(
                title = stringResource(row.titleRes),
                summary = (if (isOn) row.summaryRes else row.summaryWhenOffRes)?.let { stringResource(it) },
                icon = row.icon,
                checked = isOn,
                onCheckedChange = { onChange(SettingChange.Switch(row.setting, it)) },
            )
        }
        is SettingRow.Slider -> SliderPreferenceRow(
            title = stringResource(row.titleRes),
            value = values.numbers.getValue(row.setting),
            onValueChange = { onChange(SettingChange.Number(row.setting, it)) },
        )
        is SettingRow.Choice -> ListPreferenceRow(
            title = stringResource(row.titleRes),
            summary = row.summaryRes?.let { stringResource(it) },
            entries = stringArrayResource(row.entriesRes).toList(),
            values = stringArrayResource(row.valuesRes).toList(),
            value = values.texts.getValue(row.setting).value,
            onValueChange = { onChange(SettingChange.Text(row.setting, it)) },
        )
        is SettingRow.Typed -> EditTextPreferenceRow(
            title = stringResource(row.titleRes),
            value = values.texts.getValue(row.setting).value,
            dialogMessage = stringResource(row.messageRes),
            singleLine = false,
            onValueChange = { onChange(SettingChange.Text(row.setting, it)) },
        )
    }
}
