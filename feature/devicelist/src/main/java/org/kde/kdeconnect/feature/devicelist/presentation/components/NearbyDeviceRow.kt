/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.devicelist.R
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

/** A device to pair with. */
@Composable
internal fun NearbyDeviceRow(
    device: DeviceSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ShapeTokens.prominent)
            .background(MaterialTheme.colorScheme.surfaceBright)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KdeRowIcon(icon = device.type.icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (device.hasNewerProtocol) {
                NewerProtocolText()
            } else {
                Text(
                    text = stringResource(R.string.pairing_nearby_not_paired),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        FilledTonalButton(
            onClick = onClick,
            modifier = Modifier.height(48.dp),
            shape = ShapeTokens.pill,
            contentPadding = PaddingValues(horizontal = 22.dp),
        ) {
            Text(
                text = stringResource(R.string.pairing_pair),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun NearbyDeviceRowPreview() {
    KdeTheme {
        NearbyDeviceRow(
            device = DeviceSummary("1", "Studio Laptop", DeviceType.LAPTOP, isReachable = true, isPaired = false),
            onClick = {},
        )
    }
}
