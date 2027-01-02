/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.shapes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape

/** A shape that morphs into [target]'s outline each time [key] changes. */
@Composable
internal fun rememberMorphingShape(key: Any, target: () -> FloatArray): () -> Shape {
    val morph = remember { Morphing(target()) }
    LaunchedEffect(key) { morph.goTo(target()) }
    return { OutlineShape(morph.current()) }
}
