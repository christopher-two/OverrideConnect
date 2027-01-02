/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.customdevices.R
import org.kde.kdeconnect.feature.customdevices.presentation.CustomDeviceUiModel
import org.kde.kdeconnect.feature.customdevices.presentation.PingState
import org.kde.kdeconnect.core.designsystem.components.KdeRowAction
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape

private val RowVerticalPadding = 14.dp
private val RowContentSpacing = 14.dp
private val SwipeIconPadding = 20.dp

@Composable
fun CustomDeviceRow(
    device: CustomDeviceUiModel,
    shape: Shape,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val swipeState = rememberSwipeToDismissBoxState()

    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = {
            SwipeBackground(
                iconAlignment = when (swipeState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            )
        },
        modifier = modifier.clip(shape),
        onDismiss = { onDelete() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceBright)
                .clickable(onClick = onClick)
                .padding(horizontal = SpacingTokens.md, vertical = RowVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(RowContentSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KdeRowIcon(icon = AppIcons.Monitor)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.segment),
            ) {
                Text(
                    text = device.host.value,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = pingText(device.pingState),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            KdeRowAction(
                icon = AppIcons.Delete,
                modifier = Modifier.clickable(onClick = onDelete),
                contentDescription = stringResource(R.string.custom_device_delete),
            )
        }
    }
}

@Composable
private fun SwipeBackground(iconAlignment: Alignment) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = SwipeIconPadding),
        contentAlignment = iconAlignment,
    ) {
        Icon(
            imageVector = AppIcons.Delete,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun pingText(pingState: PingState): String = when (pingState) {
    PingState.InProgress -> stringResource(R.string.ping_in_progress)
    is PingState.Success -> stringResource(R.string.ping_result, pingState.latencyMillis)
    PingState.Failed -> stringResource(R.string.ping_failed)
}

@KdePortraitThemePreviews
@Composable
private fun CustomDeviceRowPreview() {
    KdeTheme {
        DeviceHost.parse("192.168.1.1")?.let { host ->
            CustomDeviceRow(
                device = CustomDeviceUiModel(host, PingState.Success(latencyMillis = 12)),
                shape = segmentShape(0, 1),
                onClick = {},
                onDelete = {},
            )
        }
    }
}
