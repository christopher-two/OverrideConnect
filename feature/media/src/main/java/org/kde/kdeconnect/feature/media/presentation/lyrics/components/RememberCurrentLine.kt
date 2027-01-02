/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import org.kde.kdeconnect.feature.media.domain.lyrics.LrcParser
import org.kde.kdeconnect.feature.media.domain.model.LyricLine

/** The verse being sung, or -1. Only changes when the verse does, however often the position moves. */
@Composable
internal fun rememberCurrentLine(lines: List<LyricLine>, position: () -> Long): Int {
    val current by remember(lines) { derivedStateOf { LrcParser.lineAt(lines, position()) } }
    return current
}
