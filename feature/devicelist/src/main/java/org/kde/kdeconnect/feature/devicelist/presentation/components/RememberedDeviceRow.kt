/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

/** A paired device that is out of reach. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun RememberedDeviceRow(
    device: DeviceSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.shapes(shape = ShapeTokens.compact),
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
        ),
        leadingContent = {
            KdeShapeBadge(
                size = 48.dp,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Icon(
                    imageVector = device.type.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        supportingContent = if (device.hasNewerProtocol) {
            { NewerProtocolText() }
        } else {
            null
        },
        content = {
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
    )
}

@KdePortraitThemePreviews
@Composable
private fun RememberedDeviceRowPreview() {
    KdeTheme {
        RememberedDeviceRow(
            device = DeviceSummary("1", "Studio Laptop", DeviceType.LAPTOP, isReachable = false, isPaired = true),
            onClick = {},
        )
    }
}
