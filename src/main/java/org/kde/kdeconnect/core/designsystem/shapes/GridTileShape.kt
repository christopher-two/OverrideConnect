/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.shapes

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

/** The shape of a tile in a grid: each of four in a row has a different corner more open than the others. */
fun gridTileShape(index: Int): RoundedCornerShape {
    val open = CornerSize(44.dp)
    val corner = ShapeTokens.standard.topStart
    return when (index % 4) {
        0 -> RoundedCornerShape(topStart = open, topEnd = corner, bottomEnd = corner, bottomStart = corner)
        1 -> RoundedCornerShape(topStart = corner, topEnd = open, bottomEnd = corner, bottomStart = corner)
        2 -> RoundedCornerShape(topStart = corner, topEnd = corner, bottomEnd = corner, bottomStart = open)
        else -> RoundedCornerShape(topStart = corner, topEnd = corner, bottomEnd = open, bottomStart = corner)
    }
}
