/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import android.graphics.PointF
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs
import kotlin.math.max

/**
 * Two and three finger taps, and three finger swipes.
 *
 * @param swipeDistance how far, in pixels, three fingers must travel to count as a swipe
 */
class MultiFingerGestureDetector(
    private val listener: MultiFingerGestureListener,
    private val swipeDistance: Float,
) {
    private val tapTimeout = ViewConfiguration.getTapTimeout() + 100
    private var firstDownTime = 0L
    private var isGestureHandled = false

    // State of a gesture that reached three fingers
    private var hasThreeFingers = false
    private var hasMoved = false
    private var hasSwiped = false
    /** The centre of the fingers when they were put down, or null if it has to be taken again. */
    private var anchor: PointF? = null

    /**
     * Returns true when the event belongs to a multi-finger gesture, so that it must not also move
     * the pointer, scroll or click. That is the case for the rest of the gesture once three fingers
     * have touched the pad.
     */
    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isGestureHandled = false
                hasThreeFingers = false
                hasMoved = false
                hasSwiped = false
                anchor = null
                firstDownTime = event.eventTime
            }
            MotionEvent.ACTION_POINTER_DOWN -> if (event.pointerCount >= 3) {
                hasThreeFingers = true
                anchor = centreOf(event)
            }
            MotionEvent.ACTION_MOVE -> if (hasThreeFingers && event.pointerCount >= 3) trackSwipe(event)
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.eventTime - firstDownTime <= tapTimeout && !isGestureHandled) tap(event.pointerCount)
                firstDownTime = 0
                // The fingers left on the pad have a different centre
                anchor = null
            }
        }
        return isGestureHandled || hasThreeFingers
    }

    private fun tap(fingers: Int) {
        if (fingers == 3 && !hasMoved) {
            isGestureHandled = true
            listener.onThreeFingerTap()
        } else if (fingers == 2 && !hasThreeFingers) {
            isGestureHandled = true
            listener.onTwoFingerTap()
        }
    }

    private fun trackSwipe(event: MotionEvent) {
        val centre = centreOf(event)
        val start = anchor
        if (start == null) {
            anchor = centre
            return
        }
        val dx = centre.x - start.x
        val dy = centre.y - start.y
        val distance = max(abs(dx), abs(dy))
        if (distance > swipeDistance / 4) hasMoved = true
        if (!hasSwiped && distance >= swipeDistance) {
            hasSwiped = true
            listener.onThreeFingerSwipe(
                when {
                    abs(dx) > abs(dy) -> if (dx < 0) SwipeDirection.Left else SwipeDirection.Right
                    dy < 0 -> SwipeDirection.Up
                    else -> SwipeDirection.Down
                }
            )
        }
    }

    private fun centreOf(event: MotionEvent): PointF {
        val fingers = 0 until event.pointerCount
        return PointF(
            fingers.sumOf { event.getX(it).toDouble() }.toFloat() / event.pointerCount,
            fingers.sumOf { event.getY(it).toDouble() }.toFloat() / event.pointerCount,
        )
    }
}
