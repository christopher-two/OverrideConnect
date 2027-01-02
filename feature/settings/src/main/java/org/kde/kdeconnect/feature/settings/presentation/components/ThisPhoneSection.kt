/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.KdeToggleGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.settings.R
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.model.ThemeMode

@Composable
internal fun ThisPhoneSection(
    deviceName: String,
    appearance: Appearance,
    notification: ServiceNotification,
    onRename: () -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
    onNotificationVisibleChange: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    PreferenceCategory(title = stringResource(R.string.settings_this_phone_section))
    KdeGroup {
        PreferenceRow(
            title = stringResource(R.string.settings_rename),
            summary = deviceName,
            icon = AppIcons.PhoneAndroid,
            actionIcon = AppIcons.Edit,
            onClick = onRename,
        )
        OptionsCard(title = stringResource(R.string.theme_dialog_title)) {
            KdeToggleGroup(
                options = ThemeMode.entries.map { stringResource(it.labelRes) },
                selectedIndex = appearance.themeMode.ordinal,
                onSelect = { onAppearanceChange(appearance.copy(themeMode = ThemeMode.entries[it])) },
            )
        }
        if (notification == ServiceNotification.ManagedBySystem) {
            PreferenceRow(
                title = stringResource(R.string.setting_persistent_notification_oreo),
                summary = stringResource(R.string.setting_persistent_notification_description),
                icon = AppIcons.NotificationsActive,
                onClick = onOpenNotificationSettings,
            )
        } else {
            SwitchPreferenceRow(
                title = stringResource(R.string.setting_persistent_notification),
                checked = notification == ServiceNotification.Shown,
                icon = AppIcons.NotificationsActive,
                onCheckedChange = onNotificationVisibleChange,
            )
        }
    }
}

@get:StringRes
private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.System -> R.string.theme_label_auto
        ThemeMode.Light -> R.string.theme_label_light
        ThemeMode.Dark -> R.string.theme_label_dark
        ThemeMode.Black -> R.string.theme_label_black
    }
