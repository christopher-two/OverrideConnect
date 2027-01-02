/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.R as DeviceR
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.share.R
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget

/** The devices that are there stand out from the ones that will get it later. */
@Composable
fun ShareTargetCard(target: ShareTarget, onClick: () -> Unit) {
    val containerColor: Color
    val contentColor: Color
    val badgeColor: Color
    val badgeContentColor: Color
    if (target.isReachable) {
        containerColor = MaterialTheme.colorScheme.primaryContainer
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        badgeColor = MaterialTheme.colorScheme.primary
        badgeContentColor = MaterialTheme.colorScheme.onPrimary
    } else {
        containerColor = MaterialTheme.colorScheme.surfaceBright
        contentColor = MaterialTheme.colorScheme.onSurface
        badgeColor = MaterialTheme.colorScheme.surfaceContainerHighest
        badgeContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShapeTokens.hero)
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
    ) {
        KdeShapeBadge(size = 64.dp, containerColor = badgeColor) {
            Icon(
                imageVector = target.type.icon,
                contentDescription = null,
                tint = badgeContentColor,
                modifier = Modifier.size(30.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = target.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (target.isReachable) {
                Text(
                    text = stringResource(R.string.share_device_ready),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
            } else {
                NotReachableWarning()
            }
        }
        Icon(
            imageVector = AppIcons.Upload,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
private fun NotReachableWarning() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
    ) {
        Icon(
            imageVector = AppIcons.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(DeviceR.string.runcommand_notreachable),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@KdeThemePreviews
@Composable
private fun ShareTargetCardPreview() {
    KdeTheme {
        ShareTargetCard(target = ShareTarget("1", "Studio Laptop", DeviceType.LAPTOP, isReachable = true), onClick = {})
    }
}
