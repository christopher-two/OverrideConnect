/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.pow
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteKey
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings

/**
 * Turns what the fingers do on the touchpad into what the mouse has to do.
 *
 * @param dpi the one of the screen, so that the pointer moves the same on all of them
 * @param swipeDistance how far, in pixels, three fingers must travel to count as a swipe
 */
class TouchpadGestures(
    context: Context,
    dpi: Float,
    swipeDistance: Float,
    private val onInput: (RemoteInput) -> Unit,
    private val onPointerTaken: (Boolean) -> Unit,
    private val onHapticFeedback: () -> Unit,
) {
    var settings: TouchpadSettings = TouchpadSettings()
        set(value) {
            if (field.acceleration != value.acceleration) accelerator = PointerAccelerator(value.acceleration)
            field = value
        }

    private val dpiFactor = STANDARD_DPI / dpi
    private var accelerator = PointerAccelerator(settings.acceleration)
    private val detector = GestureDetector(context, OneFingerListener())
    private val multiFingerDetector = MultiFingerGestureDetector(MultiFingerListener(), swipeDistance)

    private var previousX = 0f
    private var previousY = 0f
    private var trackedPointerId = MotionEvent.INVALID_POINTER_ID
    private var isFingerDown = false
    private var isScrolling = false
    private var scrolledX = 0.0
    private var scrolledY = 0.0

    /** After a double tap, it isn't known yet whether it's a click or the start of a drag. */
    private var isMaybeDragging = false
    private var isDragging = false
    private var squaredDragDistance = 0f

    /** Always takes the event: refusing the first one would lose all those that follow. */
    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isFingerDown = true
                // Before the detectors run: they keep the second one of a double tap
                isScrolling = false
                track(event)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> isFingerDown = false
        }
        handle(event)
        onPointerTaken(isFingerDown && !isDragging)
        return true
    }

    fun onWheel(dx: Float, dy: Float) = scroll(dx.toDouble(), dy.toDouble()) { x, y -> RemoteInput.Scroll(x, y) }

    /** A left click ends a drag. */
    fun click(button: MouseButton) {
        if (button == MouseButton.Left && isDragging) {
            isDragging = false
            onInput(RemoteInput.Release)
        } else {
            onInput(RemoteInput.Click(button))
        }
    }

    private fun handle(event: MotionEvent) {
        if (multiFingerDetector.onTouchEvent(event)) {
            // Stop the one finger detector too: no tap, long press or scroll after this
            val cancel = MotionEvent.obtain(event)
            cancel.action = MotionEvent.ACTION_CANCEL
            detector.onTouchEvent(cancel)
            cancel.recycle()
            isMaybeDragging = false
            return
        }
        if (detector.onTouchEvent(event)) return
        if (isScrolling) {
            if (event.action != MotionEvent.ACTION_UP) return
            isScrolling = false
        }
        when (event.action) {
            MotionEvent.ACTION_MOVE -> move(event)
            MotionEvent.ACTION_UP -> if (settings.dragsWithDoubleTap) finishDrag()
        }
    }

    private fun track(event: MotionEvent) {
        trackedPointerId = event.getPointerId(0)
        previousX = event.x
        previousY = event.y
    }

    private fun move(event: MotionEvent) {
        // The position is the one of the first finger. If that is now another one, the difference isn't a movement
        if (event.getPointerId(0) != trackedPointerId) return track(event)

        val dx = (event.x - previousX) * dpiFactor * settings.pointerSpeed
        val dy = (event.y - previousY) * dpiFactor * settings.pointerSpeed
        if (isMaybeDragging) {
            squaredDragDistance += dx * dx + dy * dy
            if (squaredDragDistance >= MIN_SQUARED_DRAG_DISTANCE) startDrag()
        } else {
            val delta = accelerator.accelerate(dx, dy, event.eventTime)
            onInput(RemoteInput.Move(delta.x, delta.y))
        }
        track(event)
    }

    private fun startDrag() {
        isMaybeDragging = false
        squaredDragDistance = 0f
        isDragging = true
        onInput(RemoteInput.Hold)
    }

    private fun finishDrag() {
        if (isMaybeDragging) {
            isMaybeDragging = false
            squaredDragDistance = 0f
            onInput(RemoteInput.DoubleClick)
        } else if (isDragging) {
            isDragging = false
            onInput(RemoteInput.Release)
        }
    }

    /** Waits until there is enough to scroll. */
    private fun scroll(dx: Double, dy: Double, toInput: (x: Double, y: Double) -> RemoteInput) {
        scrolledX += dx
        scrolledY += dy
        if (abs(scrolledX) > MIN_SCROLL || abs(scrolledY) > MIN_SCROLL) {
            onInput(toInput(scrolledX, scrolledY))
            scrolledX = 0.0
            scrolledY = 0.0
        }
    }

    private inner class OneFingerListener : GestureDetector.SimpleOnGestureListener() {

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            if (e2.pointerCount <= 1) return false
            isScrolling = true
            // Close to an axis, the other one is ignored. In between, both count
            val isVertical = abs(distanceX) < abs(distanceY) * DIRECTION_LOCK_RATIO
            val isHorizontal = abs(distanceY) < abs(distanceX) * DIRECTION_LOCK_RATIO
            val factor = (settings.scrollSensitivity.coerceAtLeast(1) / 100.0).pow(SCROLL_EXPONENT)
            val direction = if (settings.isScrollReversed) -1 else 1
            scroll(
                dx = if (isVertical) 0.0 else distanceX * factor,
                dy = if (isHorizontal) 0.0 else distanceY * factor,
            ) { x, y -> RemoteInput.Scroll(-direction * x, direction * y) }
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            if (settings.dragsWithDoubleTap || isDragging) return
            onHapticFeedback()
            isDragging = true
            onInput(RemoteInput.Hold)
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            settings.oneFingerTap?.let(::click)
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            if (!isDragging) {
                if (settings.dragsWithDoubleTap) isMaybeDragging = true else onInput(RemoteInput.DoubleClick)
            }
            return true
        }

        override fun onDoubleTapEvent(e: MotionEvent): Boolean {
            val belongsToDrag = settings.dragsWithDoubleTap && (isMaybeDragging || isDragging)
            // What moves or ends a drag is for [handle]
            return !(belongsToDrag && (e.action == MotionEvent.ACTION_MOVE || e.action == MotionEvent.ACTION_UP))
        }
    }

    private inner class MultiFingerListener : MultiFingerGestureListener {

        override fun onTwoFingerTap() {
            settings.twoFingerTap?.let(::click)
        }

        override fun onThreeFingerTap() {
            settings.threeFingerTap?.let(::click)
        }

        override fun onThreeFingerSwipe(direction: SwipeDirection) {
            onHapticFeedback()
            val key = when (direction) {
                SwipeDirection.Up -> RemoteKey.Home
                SwipeDirection.Down -> RemoteKey.ShowDesktop
                // Sideways, the workspaces follow the fingers
                SwipeDirection.Left -> RemoteKey.NextWorkspace
                SwipeDirection.Right -> RemoteKey.PreviousWorkspace
            }
            onInput(RemoteInput.Press(key))
        }
    }

    private companion object {
        const val STANDARD_DPI = 240f // = hdpi
        const val MIN_SCROLL = 2.5
        const val SCROLL_EXPONENT = 1.5
        const val DIRECTION_LOCK_RATIO = 0.5f

        /** How far, squared, a finger must travel after a double tap to start dragging. */
        const val MIN_SQUARED_DRAG_DISTANCE = 25f
    }
}
