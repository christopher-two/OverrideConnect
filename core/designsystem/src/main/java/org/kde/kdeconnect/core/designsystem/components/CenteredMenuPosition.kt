/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.material3.DropdownMenuPopupPositionProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

/**
 * Centres a menu on whatever opens it, moving it only as far as needed to stay inside the window.
 * It opens downwards, or upwards when there is no room below.
 */
internal class CenteredMenuPosition(private val margin: Int) : DropdownMenuPopupPositionProvider {
    override var transformOrigin by mutableStateOf(TransformOrigin(0.5f, 0f))
        private set

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - margin).coerceAtLeast(margin)
        val x = (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(margin, maxX)
        val fitsBelow = anchorBounds.bottom + popupContentSize.height <= windowSize.height - margin
        val y = if (fitsBelow) {
            anchorBounds.bottom
        } else {
            (anchorBounds.top - popupContentSize.height).coerceAtLeast(margin)
        }
        // The opening animation grows from the point that faces the anchor
        val pivotX = (anchorBounds.center.x - x) / popupContentSize.width.coerceAtLeast(1).toFloat()
        transformOrigin = TransformOrigin(pivotX.coerceIn(0f, 1f), if (fitsBelow) 0f else 1f)
        return IntOffset(x, y)
    }
}
