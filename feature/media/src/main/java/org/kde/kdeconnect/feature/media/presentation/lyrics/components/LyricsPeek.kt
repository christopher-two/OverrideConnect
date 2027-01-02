/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.lyrics.LrcParser
import org.kde.kdeconnect.feature.media.domain.model.LyricLine
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup

/** The collapsed card at the bottom of the player: just the verse being sung. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LyricsPeek(lookup: LyricsLookup, position: () -> Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val synced = ((lookup as? LyricsLookup.Loaded)?.lyrics as? Lyrics.Synced)?.lines
    val verse = if (synced != null) {
        val current = rememberCurrentLine(synced, position)
        PeekLine(current, synced.getOrNull(current)?.text ?: LyricLine.BREAK_MARK)
    } else {
        PeekLine(-1, peekMessage(lookup))
    }

    val openLabel = stringResource(R.string.mpris_lyrics_open)
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClickLabel = openLabel, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        AnimatedContent(
            targetState = verse,
            transitionSpec = {
                slideInVertically(spatial) { it } + fadeIn(effects) togetherWith
                    slideOutVertically(spatial) { -it } + fadeOut(effects)
            },
            label = "peekLine",
        ) { shown ->
            if (synced != null) {
                PrompterVerse(shown.text, { LrcParser.sungFraction(synced, shown.index, position()) })
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = shown.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private data class PeekLine(val index: Int, val text: String)

/** What the card says when there is no verse to show. */
@Composable
private fun peekMessage(lookup: LyricsLookup): String = stringResource(
    when (lookup) {
        LyricsLookup.Off -> R.string.mpris_lyrics_peek_off
        LyricsLookup.Loading -> R.string.mpris_lyrics_searching
        LyricsLookup.NothingPlaying -> R.string.mpris_lyrics_nothing_playing
        is LyricsLookup.Loaded -> when (lookup.lyrics) {
            // Without timing there is no telling which verse is being sung
            is Lyrics.Synced, is Lyrics.Plain -> R.string.mpris_lyrics_view
            Lyrics.Instrumental -> R.string.mpris_lyrics_instrumental
            Lyrics.Failed -> R.string.mpris_lyrics_failed
            Lyrics.NotFound -> R.string.mpris_lyrics_none
        }
    }
)
