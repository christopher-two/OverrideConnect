/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeBodyMediumText
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.devicelist.R

/** Takes the place of the list while there isn't any device. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun NoDevicesPlaceholder(
    onAddDeviceByIp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(SpacingTokens.xl))
        Box(
            modifier = Modifier.size(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            LoadingIndicator(
                modifier = Modifier.size(220.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            )
            LoadingIndicator(
                modifier = Modifier.size(104.dp),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        Text(
            text = stringResource(R.string.pairing_looking_around),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        KdeBodyMediumText(
            text = stringResource(R.string.pairing_empty_explanation),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SpacingTokens.lg))
        FilledTonalButton(
            onClick = onAddDeviceByIp,
            modifier = Modifier.height(56.dp),
            shape = ShapeTokens.pill,
            contentPadding = PaddingValues(horizontal = SpacingTokens.lg),
        ) {
            Icon(
                imageVector = AppIcons.Add,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
            Text(
                text = stringResource(R.string.pairing_add_by_ip),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun NoDevicesPlaceholderPreview() {
    KdeTheme { NoDevicesPlaceholder(onAddDeviceByIp = {}) }
}
