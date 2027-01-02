/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.share

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextValue
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingRows
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingsColumn
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingRow

@Composable
internal fun ShareSettingsScreen(
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
    paddingValues: PaddingValues,
) {
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) onChange(SettingChange.Text(TextSetting.ShareFolder, uri.toString()))
    }
    SettingsColumn(paddingValues) {
        KdeGroup {
            SettingRows(shareSettingRows, values, onChange)
            PreferenceRow(
                title = stringResource(R.string.share_destination_folder_title),
                summary = values.texts[TextSetting.ShareFolder]?.let { it.label ?: it.value },
                enabled = values.isOn(SwitchSetting.CustomShareFolder),
                onClick = { folderPicker.launch(null) },
                // The mockup shows this row without an action circle; the row stays clickable.
                trailing = {},
            )
        }
    }
}

private val shareSettingRows = listOf(
    SettingRow.Switch(
        setting = SwitchSetting.CustomShareFolder,
        titleRes = R.string.share_destination_custom_title,
        summaryRes = R.string.share_destination_customize_summary_enabled,
        summaryWhenOffRes = R.string.share_destination_customize_summary_disabled,
        icon = AppIcons.Folder,
    ),
    SettingRow.Switch(
        setting = SwitchSetting.ShareNotification,
        titleRes = R.string.share_notification_preference,
        summaryRes = R.string.share_notification_preference_summary,
    ),
)

@KdeThemePreviews
@Composable
private fun ShareSettingsPreview() {
    KdeTheme {
        ShareSettingsScreen(
            values = SettingValues(
                switches = mapOf(SwitchSetting.CustomShareFolder to true),
                texts = mapOf(TextSetting.ShareFolder to TextValue("content://x", label = "/tree/primary:Work")),
            ),
            onChange = {},
            paddingValues = PaddingValues(),
        )
    }
}
