/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** Where the song or video was at some moment, which tells where it is now. */
data class PlaybackPosition(
    val reportedMs: Long,
    /** When that was, in the clock that counts since the phone started. */
    val reportedAtMs: Long,
    val rate: Double = 1.0,
    val isPlaying: Boolean = false,
) {
    fun at(nowMs: Long): Long {
        val moved = if (isPlaying) ((nowMs - reportedAtMs).coerceAtLeast(0) * rate).toLong() else 0
        return (reportedMs + moved).coerceAtLeast(0)
    }
}
