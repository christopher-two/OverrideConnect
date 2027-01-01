/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadAction

@Composable
fun rememberTouchpadGestures(
    settings: TouchpadSettings,
    onAction: (TouchpadAction) -> Unit,
): TouchpadGestures {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val swipeDistance = with(LocalDensity.current) { 48.dp.toPx() }
    val currentOnAction by rememberUpdatedState(onAction)
    val gestures = remember(context, haptics, swipeDistance) {
        TouchpadGestures(
            context = context,
            // The two axes are usually almost the same
            dpi = context.resources.displayMetrics.xdpi,
            swipeDistance = swipeDistance,
            onInput = { currentOnAction(TouchpadAction.Send(it)) },
            onPointerTaken = { currentOnAction(TouchpadAction.SetPointerTaken(it)) },
            onHapticFeedback = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
        )
    }
    SideEffect { gestures.settings = settings }
    return gestures
}
