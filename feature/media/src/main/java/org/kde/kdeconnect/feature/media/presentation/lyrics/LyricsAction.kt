/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics

import org.kde.kdeconnect.feature.media.domain.model.SongKey

sealed interface LyricsAction {
    /** @param song null if nothing is playing */
    data class Listen(val song: SongKey?) : LyricsAction
    data object Enable : LyricsAction
    data object Retry : LyricsAction
}
