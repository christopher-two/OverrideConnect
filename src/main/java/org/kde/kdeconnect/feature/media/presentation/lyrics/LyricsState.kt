/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics

import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup

data class LyricsState(val lookup: LyricsLookup = LyricsLookup.Loading) {
    val lyrics: Lyrics?
        get() = (lookup as? LyricsLookup.Loaded)?.lyrics
}
