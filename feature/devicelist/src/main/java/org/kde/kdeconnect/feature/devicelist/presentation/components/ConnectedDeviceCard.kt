/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.devicelist.R
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

/** The big card of a connected device, with what is done most often with it. */
@Composable
internal fun ConnectedDeviceCard(
    device: DeviceSummary,
    onOpen: () -> Unit,
    onSendFiles: () -> Unit,
    onControlMedia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.xs),
        shape = ShapeTokens.hero,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            DeviceIdentity(device)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
            ) {
                Button(
                    onClick = onOpen,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = ShapeTokens.pill,
                ) {
                    Text(
                        text = stringResource(R.string.pairing_open),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
                if (device.canReceiveFiles) {
                    RoundActionButton(
                        icon = AppIcons.ArrowUpward,
                        contentDescription = stringResource(UiR.string.send_files),
                        onClick = onSendFiles,
                    )
                }
                if (device.canControlMedia) {
                    RoundActionButton(
                        icon = AppIcons.MusicNote,
                        contentDescription = stringResource(UiR.string.open_mpris_controls),
                        onClick = onControlMedia,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceIdentity(device: DeviceSummary) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        KdeShapeBadge(
            size = 76.dp,
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = device.type.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(36.dp),
            )
        }
        Column(
            modifier = Modifier
                .padding(start = SpacingTokens.md)
                .weight(1f)
        ) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                ),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
            ) {
                Icon(
                    imageVector = AppIcons.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (device.batteryPercent != null) {
                        stringResource(R.string.pairing_connected_battery, device.batteryPercent)
                    } else {
                        stringResource(UiR.string.pairing_connected)
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            if (device.hasNewerProtocol) NewerProtocolText()
        }
    }
}

@Composable
private fun RoundActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
        )
    }
}

@KdePortraitThemePreviews
@Composable
private fun ConnectedDeviceCardPreview() {
    KdeTheme {
        ConnectedDeviceCard(
            device = DeviceSummary(
                id = "1",
                name = "Studio Laptop",
                type = DeviceType.LAPTOP,
                isReachable = true,
                isPaired = true,
                batteryPercent = 78,
                canReceiveFiles = true,
                canControlMedia = true,
            ),
            onOpen = {},
            onSendFiles = {},
            onControlMedia = {},
        )
    }
}
