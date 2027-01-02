/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.shapes

import androidx.compose.foundation.shape.RoundedCornerShape
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

/**
 * Corner shape for item [index] of [count] in a rounded list: the first and last items get large
 * outer corners, the items in between small ones. Use with `Modifier.clip` on each lazy item.
 */
fun segmentShape(index: Int, count: Int): RoundedCornerShape {
    val outer = ShapeTokens.prominent.topStart
    val inner = ShapeTokens.compact.topStart
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
