/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class CenteredMenuPositionTest {
    private val window = IntSize(1000, 2000)
    private val menu = IntSize(300, 200)

    private fun position(anchor: IntRect) =
        CenteredMenuPosition(margin = 10).calculatePosition(anchor, window, LayoutDirection.Ltr, menu)

    @Test
    fun centresUnderAFullWidthAnchor() {
        assertEquals(IntOffset(350, 640), position(IntRect(0, 600, 1000, 640)))
    }

    @Test
    fun staysInsideTheWindowNextToAnEdge() {
        assertEquals(IntOffset(690, 100), position(IntRect(920, 20, 1000, 100)))
    }

    @Test
    fun opensUpwardsWhenThereIsNoRoomBelow() {
        assertEquals(IntOffset(350, 1700), position(IntRect(0, 1900, 1000, 1940)))
    }
}
