/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import androidx.compose.runtime.mutableStateMapOf

/**
 * Whether subtitles and full screen are taken to be on, per player. The computer never says, so
 * this is what was asked for from here, and it can be corrected by hand.
 */
internal object VideoKeyMarks {
    val subtitles = mutableStateMapOf<String, Boolean>()
    val fullscreen = mutableStateMapOf<String, Boolean>()
}
