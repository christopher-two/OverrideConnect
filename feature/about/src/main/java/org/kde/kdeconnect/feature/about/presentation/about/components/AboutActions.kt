/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.about.R
import org.kde.kdeconnect.feature.navigation.R as NavigationR

@Composable
internal fun AboutActions(
    onReportBug: () -> Unit,
    onOpenSourceCode: () -> Unit,
    onOpenLicenses: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.md),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        ActionTile(
            icon = AppIcons.BugReport,
            label = stringResource(R.string.report_bug),
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            onClick = onReportBug,
            modifier = Modifier.weight(1f),
        )
        ActionTile(
            icon = AppIcons.Code,
            label = stringResource(R.string.source_code),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            onClick = onOpenSourceCode,
            modifier = Modifier.weight(1f),
        )
        ActionTile(
            icon = AppIcons.Description,
            label = stringResource(NavigationR.string.licenses),
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            onClick = onOpenLicenses,
            modifier = Modifier.weight(1f),
        )
    }
}

/** An icon in a tile, with its label below. */
@Composable
private fun ActionTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = ShapeTokens.standard,
            color = containerColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
    }
}

@KdePortraitThemePreviews
@Composable
private fun AboutActionsPreview() {
    KdeTheme { AboutActions(onReportBug = {}, onOpenSourceCode = {}, onOpenLicenses = {}) }
}
