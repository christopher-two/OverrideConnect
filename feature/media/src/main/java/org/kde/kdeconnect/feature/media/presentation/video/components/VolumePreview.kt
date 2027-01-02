/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

/** A bar that fills with the volume while it's dragged, from 0 to 100. */
@Composable
internal fun VolumePreview(volume: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .padding(14.dp)
            .width(36.dp)
            .fillMaxHeight()
            .clip(ShapeTokens.pill)
            .background(colors.surfaceContainerHighest.copy(alpha = 0.85f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(volume / 100f)
                .background(colors.primary)
        )
        Icon(
            imageVector = AppIcons.VolumeUp,
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = SpacingTokens.sm)
                .size(18.dp),
            tint = if (volume > 10) colors.onPrimary else colors.onSurface,
        )
    }
}
