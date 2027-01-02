/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.device.R
import org.kde.kdeconnect.feature.device.domain.model.Battery

@Composable
internal fun DeviceStatusChips(
    networkTypes: List<String>,
    battery: Battery?,
    modifier: Modifier = Modifier,
) {
    val connected = stringResource(UiR.string.pairing_connected)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusChip(
            icon = AppIcons.Wifi,
            text = if (networkTypes.isEmpty()) connected else "$connected · ${networkTypes.joinToString(", ")}",
        )
        if (battery != null) {
            StatusChip(
                icon = AppIcons.Bolt,
                text = stringResource(
                    if (battery.isCharging) R.string.device_battery_charging else R.string.device_battery,
                    battery.percent,
                ),
            )
        }
    }
}

@Composable
private fun StatusChip(icon: ImageVector, text: String) {
    Surface(
        shape = ShapeTokens.pill,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = SpacingTokens.sm),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun DeviceStatusChipsPreview() {
    KdeTheme {
        DeviceStatusChips(networkTypes = listOf("5G"), battery = Battery(percent = 78, isCharging = true))
    }
}
