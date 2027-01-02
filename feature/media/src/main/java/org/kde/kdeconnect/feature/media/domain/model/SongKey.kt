/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** What identifies a song when asking for its lyrics. */
data class SongKey(val title: String, val artist: String, val album: String, val durationSec: Long)
