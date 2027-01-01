/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about

/** Tells when something is tapped three times in a row, fast. */
internal class TripleTapDetector {

    private var tapCount = 0
    private var firstTapMillis = 0L

    /** Returns true with the third tap. */
    fun onTap(nowMillis: Long): Boolean {
        if (tapCount == 0 || nowMillis - firstTapMillis > MAX_DURATION_MILLIS) {
            tapCount = 0
            firstTapMillis = nowMillis
        }
        tapCount++
        if (tapCount < 3) return false
        tapCount = 0
        return true
    }

    private companion object {
        const val MAX_DURATION_MILLIS = 500
    }
}
