/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.model

import org.kde.kdeconnect.core.picture.Picture

/** What a media player of the device is playing. */
data class NowPlaying(
    val playerName: String,
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val canPlayPause: Boolean,
    /** Null while it's being fetched, or if there is none. */
    val cover: Picture? = null,
    /** The address of the cover, even while it's being fetched. */
    val coverUrl: String = "",
)
