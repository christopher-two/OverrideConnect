/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.presenter.R

/** Points at the slides for as long as it's held. */
@Composable
fun PointerButton(onHold: () -> Unit, onRelease: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val currentOnHold by rememberUpdatedState(onHold)
    val currentOnRelease by rememberUpdatedState(onRelease)
    // It can still be held when the screen is left, and then the pointer mustn't stay on
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { currentOnRelease() }
    Button(
        onClick = {},
        modifier = modifier
            .height(SideButtonHeight)
            .pointerInput(haptics) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentOnHold()
                    try {
                        // The hand moves while it points: that must not scroll the screen
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        } while (event.changes.any { it.pressed })
                    } finally {
                        currentOnRelease()
                    }
                    haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                }
            },
        shape = ShapeTokens.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        PresenterSideButtonContent(icon = AppIcons.Sensors, label = stringResource(R.string.presenter_hold_to_point))
    }
}

@KdeThemePreviews
@Composable
private fun PointerButtonPreview() {
    KdeTheme {
        PointerButton(onHold = {}, onRelease = {})
    }
}
