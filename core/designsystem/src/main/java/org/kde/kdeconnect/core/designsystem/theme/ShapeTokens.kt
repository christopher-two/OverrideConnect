/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** The radii of the app, from the smallest to the largest. */
object ShapeTokens {

    /** The inner corners of a group of rows, and small thumbnails. */
    val compact = RoundedCornerShape(8.dp)

    /** Icon tiles and small covers. */
    val tile = RoundedCornerShape(16.dp)

    /** Ordinary cards and buttons. */
    val standard = RoundedCornerShape(24.dp)

    /** Groups of rows, text fields and cards that stand out. */
    val prominent = RoundedCornerShape(28.dp)

    /** The player and other brand moments. */
    val expressive = RoundedCornerShape(32.dp)

    /** The main card at the top of a screen. */
    val hero = RoundedCornerShape(36.dp)

    /** The big buttons of a remote control. */
    val control = RoundedCornerShape(40.dp)

    /** A surface that takes gestures, such as the touchpad. */
    val pad = RoundedCornerShape(44.dp)

    /** The one button that fills most of its screen. */
    val giant = RoundedCornerShape(64.dp)

    /** Bottom sheets. */
    val sheet = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)

    /** Sheets that come from the side. */
    val sideSheet = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)

    /** A handle that stands on top of a card. */
    val tab = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

    /** Only the half that comes first is round, or the other one. */
    val pillStart = RoundedCornerShape(topStartPercent = 50, bottomStartPercent = 50)
    val pillEnd = RoundedCornerShape(topEndPercent = 50, bottomEndPercent = 50)

    /** Chips, badges and round controls. */
    val pill = CircleShape
}
