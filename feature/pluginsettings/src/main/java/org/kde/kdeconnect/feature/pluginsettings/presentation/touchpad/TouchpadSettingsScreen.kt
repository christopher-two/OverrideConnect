/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.touchpad

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.designsystem.components.KdeThickSlider
import org.kde.kdeconnect.core.designsystem.components.KdeToggleGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextValue
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingGroups
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingsColumn

@Composable
internal fun TouchpadSettingsScreen(
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
    paddingValues: PaddingValues,
) {
    SettingsColumn(paddingValues) {
        PreferenceCategory(title = stringResource(R.string.mousepad_taps_section))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.md),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            TAPS.forEach { (setting, fingersRes) ->
                TapChoiceCard(
                    fingers = stringResource(fingersRes),
                    entries = stringArrayResource(R.array.mousepad_tap_entries).toList(),
                    values = stringArrayResource(R.array.mousepad_tap_values).toList(),
                    value = values.texts[setting]?.value.orEmpty(),
                    onValueChange = { onChange(SettingChange.Text(setting, it)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        ToggleSetting(
            setting = TextSetting.PointerSensitivity,
            titleRes = R.string.mousepad_sensitivity_settings_title,
            entriesRes = R.array.mousepad_sensitivity_entries,
            valuesRes = R.array.mousepad_sensitivity_values,
            values = values,
            onChange = onChange,
        )
        ToggleSetting(
            setting = TextSetting.PointerAcceleration,
            titleRes = R.string.mousepad_acceleration_profile_settings_title,
            entriesRes = R.array.mousepad_acceleration_profile_entries,
            valuesRes = R.array.mousepad_acceleration_profile_values,
            values = values,
            onChange = onChange,
        )
        ScrollSensitivity(
            value = values.numbers[NumberSetting.ScrollSensitivity] ?: NumberSetting.ScrollSensitivity.default,
            onValueChange = { onChange(SettingChange.Number(NumberSetting.ScrollSensitivity, it)) },
        )
        SettingGroups(touchpadSettingGroups, values, onChange)
    }
}

private val TAPS = listOf(
    TextSetting.SingleTap to R.string.mousepad_tap_fingers_1,
    TextSetting.DoubleTap to R.string.mousepad_tap_fingers_2,
    TextSetting.TripleTap to R.string.mousepad_tap_fingers_3,
)

@Composable
private fun ToggleSetting(
    setting: TextSetting,
    @StringRes titleRes: Int,
    @ArrayRes entriesRes: Int,
    @ArrayRes valuesRes: Int,
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
) {
    val options = stringArrayResource(valuesRes)
    PreferenceCategory(title = stringResource(titleRes))
    KdeToggleGroup(
        options = stringArrayResource(entriesRes).toList(),
        selectedIndex = options.indexOf(values.texts[setting]?.value),
        onSelect = { onChange(SettingChange.Text(setting, options[it])) },
        modifier = Modifier.padding(horizontal = SpacingTokens.md),
        containerColor = MaterialTheme.colorScheme.surfaceBright,
    )
}

@Composable
private fun ScrollSensitivity(value: Int, onValueChange: (Int) -> Unit) {
    // Only what is left when the finger goes up is saved
    var draft by remember(value) { mutableFloatStateOf(value.toFloat()) }
    PreferenceCategory(title = stringResource(R.string.mousepad_scroll_sensitivity_title))
    KdeThickSlider(
        value = draft,
        onValueChange = { draft = it },
        onValueChangeFinished = { onValueChange(draft.roundToInt()) },
        valueRange = 0f..100f,
        icon = null,
        modifier = Modifier.padding(horizontal = SpacingTokens.md),
    )
}

@KdeThemePreviews
@Composable
private fun TouchpadSettingsPreview() {
    KdeTheme {
        TouchpadSettingsScreen(
            values = SettingValues(
                switches = mapOf(SwitchSetting.ReverseScroll to false, SwitchSetting.MouseButtons to true),
                texts = mapOf(
                    TextSetting.SingleTap to TextValue("left"),
                    TextSetting.DoubleTap to TextValue("right"),
                    TextSetting.TripleTap to TextValue("middle"),
                    TextSetting.PointerSensitivity to TextValue("default"),
                    TextSetting.PointerAcceleration to TextValue("medium"),
                ),
            ),
            onChange = {},
            paddingValues = PaddingValues(),
        )
    }
}
