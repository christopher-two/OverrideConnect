/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsAction
import org.kde.kdeconnect.feature.media.presentation.player.components.ConnectedAction
import org.kde.kdeconnect.feature.media.presentation.player.components.ConnectedIconButtons

/**
 * The whole lyrics, or why there are none.
 *
 * @param isLarge whether there is a whole column for them
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LyricsPanel(
    lookup: LyricsLookup,
    position: () -> Long,
    isLarge: Boolean,
    onAction: (LyricsAction) -> Unit,
    onSeek: ((Long) -> Unit)?,
    onClose: (() -> Unit)?,
    onShare: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        // In a short window the verses shrink, so that there is room to read
        val isCompact = maxHeight < 240.dp
        when (lookup) {
            LyricsLookup.Off -> LyricsConsent(onEnable = { onAction(LyricsAction.Enable) }, onNotNow = onClose)
            LyricsLookup.NothingPlaying -> LyricsMessage(stringResource(R.string.mpris_lyrics_nothing_playing))
            LyricsLookup.Loading -> LoadingIndicator(
                Modifier
                    .size(64.dp)
                    .align(Alignment.Center)
            )
            is LyricsLookup.Loaded -> when (val lyrics = lookup.lyrics) {
                is Lyrics.Synced -> BelowButtons(isCompact) {
                    key(lyrics) { SyncedVerses(lyrics.lines, position, isLarge, isCompact, onSeek) }
                }
                is Lyrics.Plain -> BelowButtons(isCompact) {
                    key(lyrics) {
                        VerseList(count = lyrics.lines.size, follow = null) { index, distance, _ ->
                            VerseText(AnnotatedString(lyrics.lines[index]), distance, isLarge, isCompact, onClick = null)
                        }
                    }
                }
                Lyrics.Instrumental -> LyricsMessage(stringResource(R.string.mpris_lyrics_instrumental))
                Lyrics.Failed -> LyricsMessage(stringResource(R.string.mpris_lyrics_failed)) {
                    Button(onClick = { onAction(LyricsAction.Retry) }) {
                        Text(stringResource(R.string.mpris_lyrics_retry))
                    }
                }
                Lyrics.NotFound -> LyricsMessage(
                    title = stringResource(R.string.mpris_lyrics_none),
                    text = stringResource(R.string.mpris_lyrics_none_hint),
                )
            }
        }

        ConnectedIconButtons(
            actions = listOfNotNull(
                onShare?.let { ConnectedAction(AppIcons.Share, stringResource(R.string.mpris_share_lyrics), it) },
                onClose?.let { ConnectedAction(AppIcons.ChevronDown, stringResource(R.string.mpris_lyrics_close), it) },
            ),
            buttonSize = DpSize(52.dp, 44.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        )
    }
}

/** The buttons get a strip of their own, so that they never cover a verse. */
@Composable
private fun BelowButtons(isCompact: Boolean, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = if (isCompact) 56.dp else 64.dp, bottom = if (isCompact) 0.dp else 12.dp)
    ) {
        content()
    }
}
