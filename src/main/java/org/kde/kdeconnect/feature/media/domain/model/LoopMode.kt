/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

enum class LoopMode {
    Off,
    Track,
    Playlist,
    ;

    /** The one that comes after it each time the user asks to change. */
    val next: LoopMode
        get() = entries[(ordinal + 1) % entries.size]
}
