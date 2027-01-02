/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.navigation.R as NavigationR
import org.kde.kdeconnect.feature.settings.R
import org.kde.kdeconnect.feature.settings.domain.model.ConnectionSettings

@Composable
internal fun ConnectionSection(
    connection: ConnectionSettings,
    onOpenTrustedNetworks: () -> Unit,
    onOpenCustomDevices: () -> Unit,
    onBluetoothEnabledChange: (Boolean) -> Unit,
) {
    PreferenceCategory(title = stringResource(R.string.settings_connection_section))
    KdeGroup {
        PreferenceRow(
            title = stringResource(NavigationR.string.trusted_networks),
            summary = stringResource(
                if (connection.isAnyNetworkTrusted) {
                    R.string.trusted_networks_summary_all
                } else {
                    R.string.trusted_networks_summary_some
                }
            ),
            icon = AppIcons.Wifi,
            onClick = onOpenTrustedNetworks,
        )
        PreferenceRow(
            title = stringResource(R.string.custom_device_list),
            summary = stringResource(R.string.custom_devices_settings_summary, connection.customHostCount),
            icon = AppIcons.Add,
            onClick = onOpenCustomDevices,
        )
        SwitchPreferenceRow(
            title = stringResource(R.string.enable_bluetooth),
            checked = connection.isBluetoothEnabled,
            icon = AppIcons.Bluetooth,
            summary = stringResource(R.string.bluetooth_beta_summary),
            onCheckedChange = onBluetoothEnabledChange,
        )
    }
}
