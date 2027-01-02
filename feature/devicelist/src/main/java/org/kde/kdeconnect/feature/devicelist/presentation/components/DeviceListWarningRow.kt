/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeBodyMediumText
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.devicelist.R
import org.kde.kdeconnect.feature.devicelist.presentation.DeviceListWarning

@Composable
internal fun DeviceListWarningRow(
    warning: DeviceListWarning,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = SpacingTokens.md, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        Icon(
            imageVector = if (warning == DeviceListWarning.NoNetwork) AppIcons.Wifi else AppIcons.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        KdeBodyMediumText(text = stringResource(warning.messageRes))
    }
}

@get:StringRes
private val DeviceListWarning.messageRes: Int
    get() = when (this) {
        DeviceListWarning.NoLocalNetworkPermission -> R.string.pairing_missing_local_network_permission
        DeviceListWarning.NoNotificationsPermission -> R.string.no_notifications
        DeviceListWarning.DuplicateNames -> R.string.pairing_duplicate_names
        DeviceListWarning.UntrustedNetwork -> R.string.on_non_trusted_message
        DeviceListWarning.NoNetwork -> R.string.no_wifi
    }

@KdePortraitThemePreviews
@Composable
private fun DeviceListWarningRowPreview() {
    KdeTheme {
        DeviceListWarningRow(warning = DeviceListWarning.UntrustedNetwork, onClick = null)
    }
}
