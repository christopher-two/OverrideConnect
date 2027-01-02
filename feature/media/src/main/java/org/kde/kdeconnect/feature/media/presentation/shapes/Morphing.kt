/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.shapes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring

/** An outline on its way from one shape to another. */
internal class Morphing(start: FloatArray) {
    private var from = start
    private var to = start
    private val progress = Animatable(1f)

    fun current(): FloatArray = lerpOutline(from, to, progress.value)

    suspend fun goTo(next: FloatArray) {
        if (next.contentEquals(to)) return
        from = current()
        to = next
        progress.snapTo(0f)
        progress.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 200f))
    }
}
