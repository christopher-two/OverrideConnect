/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

/** What tells whether a player shows a video. */
internal data class VideoSign(
    val playerName: String,
    val isVideo: Boolean,
    val isCoverPending: Boolean,
    val isUntitled: Boolean,
)
