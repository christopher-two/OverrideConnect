/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.kde.kdeconnect.feature.media.domain.model.MediaSite
import org.kde.kdeconnect.feature.media.domain.model.Player

private const val MIN_SCREEN_ASPECT = 1.5f

/** The other device doesn't say whether it plays a song or a video, so it has to be guessed. */
internal fun Player.looksLikeVideo(): Boolean {
    if (isMusicApp(name)) return false
    MediaSite.of(url)?.let { return it.isVideo }
    for (file in listOf(url, title)) {
        if (isVideoFile(file)) return true
        if (isAudioFile(file)) return false
    }
    // Songs come tagged with their album, videos don't
    if (album.isNotBlank()) return false
    val coverAspect = cover?.let { it.width.toFloat() / it.height }
    return isVideoApp(name) || (coverAspect != null && coverAspect >= MIN_SCREEN_ASPECT)
}
