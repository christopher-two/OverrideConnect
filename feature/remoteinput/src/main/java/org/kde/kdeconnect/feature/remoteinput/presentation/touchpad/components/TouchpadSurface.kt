/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.remoteinput.R
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures.TouchpadGestures

/** The only part of the screen that takes gestures: a parent would also see the taps that are meant for the buttons. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TouchpadSurface(
    gestures: TouchpadGestures,
    dragsWithDoubleTap: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(ShapeTokens.pad)
            .background(MaterialTheme.colorScheme.surfaceBright)
            .pointerInput(gestures) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        // Compose counts the vertical axis of the wheel the other way around
                        if (event.type == PointerEventType.Scroll) {
                            event.changes.forEach { gestures.onWheel(it.scrollDelta.x, -it.scrollDelta.y) }
                        }
                    }
                }
            }
            .pointerInteropFilter { gestures.onTouchEvent(it) },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KdeShapeBadge(
                size = 88.dp,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Icon(
                    imageVector = AppIcons.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(40.dp),
                )
            }
            Text(
                text = stringResource(R.string.mousepad_hint_pointer),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GestureHint(R.string.mousepad_hint_tap)
                GestureHint(
                    if (dragsWithDoubleTap) R.string.mousepad_hint_tap_drag else R.string.mousepad_hint_tap_no_drag
                )
            }
        }
    }
}

@Composable
private fun GestureHint(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}
