/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.shapes

import androidx.compose.foundation.shape.RoundedCornerShape
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

/** The shape of one of several tiles joined side by side: only the ends of the group are round. */
fun horizontalSegmentShape(index: Int, count: Int): RoundedCornerShape {
    val outer = ShapeTokens.standard.topStart
    val inner = ShapeTokens.compact.topStart
    val start = if (index == 0) outer else inner
    val end = if (index == count - 1) outer else inner
    return RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start)
}
