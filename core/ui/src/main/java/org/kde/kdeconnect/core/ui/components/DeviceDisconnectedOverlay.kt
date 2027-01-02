/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.common.R as CommonR
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.ui.R

/**
 * Covers the content it's placed over with a "device not reachable" message while the device is
 * disconnected, blocking any interaction with what's below. Shows nothing while it's reachable.
 * If [onRefresh] is provided, a large refresh button is shown under the message.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DeviceDisconnectedOverlay(
    isReachable: Boolean,
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null,
) {
    if (isReachable) return

    Column(
        modifier = modifier
            .fillMaxSize()
            // Translucent, so the controls below look grayed out
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.97f))
            // Consume the touches, so they don't reach the controls below
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KdeShapeBadge(
            size = 168.dp,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialShapes.Cookie12Sided,
        ) {
            Icon(
                imageVector = AppIcons.PhonelinkOff,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
        Text(
            text = stringResource(CommonR.string.error_not_reachable),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp),
        )
        Text(
            text = stringResource(R.string.unreachable_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        if (onRefresh != null) {
            Button(
                onClick = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
                    .height(ButtonDefaults.LargeContainerHeight),
                contentPadding = ButtonDefaults.LargeContentPadding,
            ) {
                Text(
                    text = stringResource(R.string.refresh),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
