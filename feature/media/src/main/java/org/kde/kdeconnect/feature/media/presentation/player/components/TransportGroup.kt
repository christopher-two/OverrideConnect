/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R

/**
 * Play, with a button on each side if there is something for them to do.
 *
 * @param hasRoundSides whether the sides stay round, instead of taking the shape that play leaves
 */
@Composable
internal fun TransportGroup(
    isPlaying: Boolean,
    isPlayEnabled: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    previous: TransportSide? = null,
    next: TransportSide? = null,
    hasRoundSides: Boolean = false,
) {
    // The round shape moves from play to its neighbours when the music stops
    val sideCorner = if (hasRoundSides) 56.dp else if (isPlaying) 44.dp else 28.dp
    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
        previous?.let { SideButton(it, sideCorner) }
        TransportButton(
            label = stringResource(if (isPlaying) R.string.mpris_pause else R.string.mpris_play),
            onClick = onPlayPause,
            isEnabled = isPlayEnabled,
            restWeight = 1.9f,
            corner = if (isPlaying) 28.dp else 44.dp,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            PlayPauseGlyph(isPlaying = isPlaying, color = LocalContentColor.current, modifier = Modifier.size(40.dp))
        }
        next?.let { SideButton(it, sideCorner) }
    }
}

@Composable
private fun RowScope.SideButton(side: TransportSide, corner: Dp) = TransportButton(
    label = side.label,
    onClick = side.onClick,
    isEnabled = side.isEnabled,
    restWeight = 1f,
    corner = corner,
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    content = side.icon,
)
