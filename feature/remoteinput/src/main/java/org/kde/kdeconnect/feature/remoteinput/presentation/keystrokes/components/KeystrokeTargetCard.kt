/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeCard
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget

@Composable
fun KeystrokeTargetCard(target: KeystrokeTarget, onClick: () -> Unit) {
    KdeCard(onClick = onClick) {
        Row(
            modifier = Modifier.padding(SpacingTokens.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(imageVector = target.type.icon, contentDescription = null)
            Text(
                text = target.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun KeystrokeTargetCardPreview() {
    KdeTheme {
        KeystrokeTargetCard(target = KeystrokeTarget("1", "Studio Laptop", DeviceType.LAPTOP), onClick = {})
    }
}
