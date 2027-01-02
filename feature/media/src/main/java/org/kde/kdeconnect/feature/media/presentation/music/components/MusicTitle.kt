/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.presentation.format.songShareText

/**
 * Centered under the cover, or small beside it when the lyrics are open.
 *
 * @param openness how open the lyrics are, from 0 to 1
 */
@Composable
internal fun MusicTitle(player: Player?, openness: Float, onShare: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val alignment = BiasAlignment.Horizontal(-openness)
    val canShare = !player?.title.isNullOrEmpty()
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        // Balances the share button while the title is centered
        if (canShare) Spacer(Modifier.width(48.dp * (1 - openness)))
        Column(Modifier.weight(1f)) {
            Text(
                text = player?.title ?: stringResource(R.string.no_players_connected),
                style = lerp(typography.headlineMedium, typography.titleLarge, openness),
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(alignment),
            )
            Text(
                text = player?.artist.orEmpty(),
                style = typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(alignment),
            )
        }
        if (player != null && canShare) {
            IconButton(onClick = { onShare(songShareText(player.title, player.artist, player.webUrl)) }) {
                Icon(AppIcons.Share, stringResource(R.string.mpris_share_song), tint = colors.onSurfaceVariant)
            }
        }
    }
}
