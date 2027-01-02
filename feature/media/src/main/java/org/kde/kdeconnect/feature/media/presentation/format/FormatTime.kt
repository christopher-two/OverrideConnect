/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.format

/** Such as 3:05 or 1:02:03. */
internal fun formatTime(millis: Long): String {
    val seconds = millis / 1_000
    val minutes = seconds / 60
    val hours = minutes / 60
    val ending = twoDigits(seconds % 60)
    return if (hours > 0) "$hours:${twoDigits(minutes % 60)}:$ending" else "$minutes:$ending"
}

private fun twoDigits(value: Long): String = value.toString().padStart(2, '0')
