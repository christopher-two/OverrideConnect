/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import org.kde.kdeconnect.feature.media.domain.lyrics.LrcParser
import org.kde.kdeconnect.feature.media.domain.model.LyricLine

/** The verses of a song with its times: the one being sung is always in the middle. */
@Composable
internal fun SyncedVerses(
    lines: List<LyricLine>,
    position: () -> Long,
    isLarge: Boolean,
    isCompact: Boolean,
    onSeek: ((Long) -> Unit)?,
) {
    val current = rememberCurrentLine(lines, position)
    VerseList(count = lines.size, follow = current.coerceAtLeast(0)) { index, distance, follow ->
        val line = lines[index]
        VerseText(
            text = sungText(lines, index, position, isActive = index == current, isFocused = distance == 0),
            distance = distance,
            isLarge = isLarge,
            isCompact = isCompact,
            onClick = onSeek?.let { seek ->
                {
                    seek(line.timeMs)
                    follow()
                }
            },
        )
    }
}

/** A verse whose words light up as they are sung. */
@Composable
private fun sungText(
    lines: List<LyricLine>,
    index: Int,
    position: () -> Long,
    isActive: Boolean,
    isFocused: Boolean,
): AnnotatedString {
    val line = lines[index]
    val words = remember(line.text) { line.text.split(' ') }
    val sung by remember(line, isActive) {
        derivedStateOf { if (isActive) LrcParser.sungWords(lines, index, position(), words.size) else 0 }
    }
    val colors = MaterialTheme.colorScheme
    return buildAnnotatedString {
        words.forEachIndexed { i, word ->
            val color = when {
                !isActive && !isFocused -> colors.onSurfaceVariant
                i < sung -> colors.primary
                else -> colors.onSurface
            }
            withStyle(SpanStyle(color = color)) { append(word) }
            if (i < words.lastIndex) append(' ')
        }
    }
}
