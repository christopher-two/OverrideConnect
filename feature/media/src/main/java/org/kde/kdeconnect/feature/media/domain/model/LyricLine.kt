/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model


data class LyricLine(val timeMs: Long, val text: String) {

    /** Without words, it's an instrumental break. */
    val isBreak: Boolean
        get() = text == BREAK_MARK

    companion object {
        /** Shown for a verse with no words. */
        const val BREAK_MARK = "♪"
    }
}
