/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import kotlin.math.roundToInt
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTool
import org.kde.kdeconnect.feature.remoteinput.domain.model.PenEvent

private const val MM_PER_INCH = 25.4f
private const val GRID_MM = 5f

/** A grid of half a centimeter that tells what the pen does over it. */
@Composable
fun DrawingPad(
    isFingerDrawing: Boolean,
    onPenEvent: (PenEvent) -> Unit,
    onFingerDownChange: (Boolean) -> Unit,
    onTouchEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = MaterialTheme.colorScheme.surfaceContainer
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val resources = LocalResources.current
    val gridSpacing = remember(resources) { resources.displayMetrics.xdpi / MM_PER_INCH * GRID_MM }

    val currentOnPenEvent by rememberUpdatedState(onPenEvent)
    val currentOnFingerDownChange by rememberUpdatedState(onFingerDownChange)
    val currentOnTouchEnded by rememberUpdatedState(onTouchEnded)
    val currentIsFingerDrawing by rememberUpdatedState(isFingerDrawing)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull() ?: continue
                    val isFinger = change.type == PointerType.Touch
                    penEventOf(event.type, change, currentIsFingerDrawing)?.let { currentOnPenEvent(it) }
                    if (event.type == PointerEventType.Press && isFinger) currentOnFingerDownChange(true)
                    if (event.type == PointerEventType.Release) {
                        if (isFinger) currentOnFingerDownChange(false)
                        currentOnTouchEnded()
                    }
                }
            }
        },
    ) {
        drawRect(backgroundColor)
        drawGrid(gridSpacing, lineColor)
    }
}

/** Null if it's nothing that the other device has to know. */
private fun penEventOf(type: PointerEventType, change: PointerInputChange, isFingerDrawing: Boolean): PenEvent? {
    val x = change.position.x.roundToInt()
    val y = change.position.y.roundToInt()
    val isFinger = change.type == PointerType.Touch
    val tool = if (change.type == PointerType.Eraser) DrawingTool.Eraser else DrawingTool.Pen
    val pressure = when {
        !isFinger -> change.pressure.toDouble()
        isFingerDrawing -> 1.0
        else -> 0.0
    }
    return when (type) {
        PointerEventType.Enter -> PenEvent(isActive = true, x = x, y = y)
        PointerEventType.Exit -> PenEvent(isActive = false)
        PointerEventType.Press ->
            PenEvent(isActive = true, isTouching = !isFinger, tool = tool, x = x, y = y, pressure = pressure)
        PointerEventType.Release -> PenEvent(isActive = !isFinger, isTouching = false)
        PointerEventType.Move -> PenEvent(tool = tool, x = x, y = y, pressure = pressure.takeIf { change.pressed })
        else -> null
    }
}

private fun DrawScope.drawGrid(spacing: Float, color: Color) {
    var x = spacing / 2
    while (x < size.width) {
        drawLine(color = color, start = Offset(x, 0f), end = Offset(x, size.height))
        x += spacing
    }
    var y = spacing / 2
    while (y < size.height) {
        drawLine(color = color, start = Offset(0f, y), end = Offset(size.width, y))
        y += spacing
    }
}
