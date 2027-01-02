/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** What the user did from here with a video, as the other device doesn't tell it. */
data class VideoMarks(
    /** Whether the user says that it's a video, or null if it has to be guessed. */
    val isVideo: Boolean? = null,
    val hasSubtitles: Boolean = false,
    val isFullscreen: Boolean = false,
)
