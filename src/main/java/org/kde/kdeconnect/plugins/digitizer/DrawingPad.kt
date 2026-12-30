/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.digitizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

@Composable
fun DrawingPad(
    backgroundColor: Color,
    lineColor: Color,
    fingerTouchEventsEnabled: Boolean,
    onToolEvent: (ToolEvent) -> Unit,
    onFingerTouch: (Boolean) -> Unit,
    onTouchEnded: () -> Unit,
    onSizeChanged: (IntSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val xdpi = context.resources.displayMetrics.xdpi
    val gridSpacing = remember(xdpi) { xdpi / 25.4f * 5f }
    val gridOffset = remember(xdpi) { xdpi / 25.4f * 2.5f }

    val currentOnToolEvent = rememberUpdatedState(onToolEvent)
    val currentOnFingerTouch = rememberUpdatedState(onFingerTouch)
    val currentOnTouchEnded = rememberUpdatedState(onTouchEnded)
    val currentFingerTouchEnabled = rememberUpdatedState(fingerTouchEventsEnabled)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged(onSizeChanged)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull() ?: continue
                        val position = change.position
                        val x = position.x.roundToInt()
                        val y = position.y.roundToInt()
                        val isFinger = change.type == PointerType.Touch
                        val tool = if (change.type == PointerType.Eraser) {
                            ToolEvent.Tool.Rubber
                        } else {
                            ToolEvent.Tool.Pen
                        }

                        when (event.type) {
                            PointerEventType.Enter -> {
                                currentOnToolEvent.value(
                                    ToolEvent(active = true, x = x, y = y)
                                )
                            }

                            PointerEventType.Exit -> {
                                currentOnToolEvent.value(ToolEvent(active = false))
                            }

                            PointerEventType.Press -> {
                                val pressure = if (isFinger) {
                                    if (currentFingerTouchEnabled.value) 1.0 else 0.0
                                } else {
                                    change.pressure.toDouble()
                                }
                                currentOnToolEvent.value(
                                    ToolEvent(
                                        active = true,
                                        touching = !isFinger,
                                        tool = tool,
                                        x = x,
                                        y = y,
                                        pressure = pressure,
                                    )
                                )
                                if (isFinger) {
                                    currentOnFingerTouch.value(true)
                                }
                            }

                            PointerEventType.Release -> {
                                currentOnToolEvent.value(
                                    ToolEvent(
                                        active = !isFinger,
                                        touching = false,
                                    )
                                )
                                if (isFinger) {
                                    currentOnFingerTouch.value(false)
                                }
                                currentOnTouchEnded.value()
                            }

                            PointerEventType.Move -> {
                                if (change.pressed) {
                                    val pressure = if (isFinger) {
                                        if (currentFingerTouchEnabled.value) 1.0 else 0.0
                                    } else {
                                        change.pressure.toDouble()
                                    }
                                    currentOnToolEvent.value(
                                        ToolEvent(
                                            tool = tool,
                                            x = x,
                                            y = y,
                                            pressure = pressure,
                                        )
                                    )
                                } else {
                                    currentOnToolEvent.value(
                                        ToolEvent(
                                            tool = tool,
                                            x = x,
                                            y = y,
                                        )
                                    )
                                }
                            }

                            else -> Unit
                        }
                    }
                }
            }
    ) {
        drawRect(color = backgroundColor)

        var x = gridOffset
        while (x < size.width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
            )
            x += gridSpacing
        }

        var y = gridOffset
        while (y < size.height) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += gridSpacing
        }
    }
}
