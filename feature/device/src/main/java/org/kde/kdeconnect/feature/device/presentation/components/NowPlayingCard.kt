/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.core.ui.image.rememberImage
import org.kde.kdeconnect.core.ui.transition.playerContainerKey
import org.kde.kdeconnect.core.ui.transition.playerCoverKey
import org.kde.kdeconnect.core.ui.transition.sharedPlayerBounds
import org.kde.kdeconnect.feature.device.domain.model.NowPlaying

/** What the device is playing. The card grows into the player when it's tapped. */
@Composable
internal fun NowPlayingCard(
    nowPlaying: NowPlaying,
    transitionId: String,
    onClick: () -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val player = nowPlaying.playerName.replaceFirstChar { it.titlecase() }
    Surface(
        onClick = onClick,
        shape = ShapeTokens.expressive,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .sharedPlayerBounds(playerContainerKey(transitionId), ShapeTokens.expressive)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(SpacingTokens.md),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Cover(
                cover = nowPlaying.cover,
                modifier = Modifier
                    .sharedPlayerBounds(
                        key = playerCoverKey(transitionId),
                        shape = ShapeTokens.standard,
                        // Scaled, the picture falls behind its own clip when the player closes
                        isContentScaled = false,
                    )
                    .size(64.dp)
                    .clip(ShapeTokens.standard),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nowPlaying.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (nowPlaying.artist.isEmpty()) player else "${nowPlaying.artist} · $player",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledIconButton(
                onClick = onTogglePlayback,
                enabled = nowPlaying.canPlayPause,
                modifier = Modifier.size(56.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(
                    imageVector = if (nowPlaying.isPlaying) AppIcons.Pause else AppIcons.PlayArrow,
                    contentDescription = stringResource(
                        if (nowPlaying.isPlaying) R.string.mpris_pause else R.string.mpris_play
                    ),
                )
            }
        }
    }
}

/** The cover of the song when there is one, otherwise a music note. */
@Composable
private fun Cover(cover: Picture?, modifier: Modifier) {
    val image = rememberImage(cover)
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun NowPlayingCardPreview() {
    KdeTheme {
        NowPlayingCard(
            nowPlaying = NowPlaying(
                playerName = "spotify",
                title = "Song",
                artist = "Artist",
                isPlaying = true,
                canPlayPause = true,
            ),
            transitionId = "1",
            onClick = {},
            onTogglePlayback = {},
        )
    }
}
