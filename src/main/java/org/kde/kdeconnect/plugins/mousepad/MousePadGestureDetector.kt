/*
 * SPDX-FileCopyrightText: 2014 Ahmed I. Khalil <ahmedibrahimkhali@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs
import kotlin.math.max

/**
 * Multi-finger gestures of the touchpad: two and three finger taps, and three finger swipes.
 *
 * @param swipeDistance how far, in pixels, three fingers must travel to count as a swipe
 */
class MousePadGestureDetector(
    private val gestureListener: OnGestureListener,
    private val swipeDistance: Float,
) {
    private val tapTimeout = ViewConfiguration.getTapTimeout() + 100
    private var firstDownTime = 0L
    private var isGestureHandled = false

    // State of a gesture that reached three fingers
    private var threeFingers = false
    private var moved = false
    private var swiped = false
    private var anchored = false
    private var anchorX = 0f
    private var anchorY = 0f

    enum class Swipe { UP, DOWN, LEFT, RIGHT }

    interface OnGestureListener {
        fun onTripleFingerTap(ev: MotionEvent): Boolean

        fun onDoubleFingerTap(ev: MotionEvent): Boolean

        fun onThreeFingerSwipe(swipe: Swipe)
    }

    /**
     * Returns true when the event belongs to a multi-finger gesture, so that it must not also move
     * the pointer, scroll or click. That is the case for the rest of the gesture once three fingers
     * have touched the pad.
     */
    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isGestureHandled = false
                threeFingers = false
                moved = false
                swiped = false
                anchored = false
                firstDownTime = event.eventTime
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 3) {
                    threeFingers = true
                    anchor(event)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (threeFingers && event.pointerCount >= 3) {
                    trackSwipe(event)
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val count = event.pointerCount
                if (event.eventTime - firstDownTime <= tapTimeout) {
                    if (count == 3 && !moved) {
                        if (!isGestureHandled) {
                            isGestureHandled = gestureListener.onTripleFingerTap(event)
                        }
                    }
                    else if (count == 2 && !threeFingers) {
                        if (!isGestureHandled) {
                            isGestureHandled = gestureListener.onDoubleFingerTap(event)
                        }
                    }
                }
                firstDownTime = 0
                // The fingers left on the pad have a different centre
                anchored = false
            }
        }
        return isGestureHandled || threeFingers
    }

    private fun trackSwipe(event: MotionEvent) {
        if (!anchored) {
            anchor(event)
            return
        }
        val dx = centre(event, event::getX) - anchorX
        val dy = centre(event, event::getY) - anchorY
        val distance = max(abs(dx), abs(dy))
        if (distance > swipeDistance / 4) {
            moved = true
        }
        if (!swiped && distance >= swipeDistance) {
            swiped = true
            val swipe = if (abs(dx) > abs(dy)) {
                if (dx < 0) Swipe.LEFT else Swipe.RIGHT
            } else {
                if (dy < 0) Swipe.UP else Swipe.DOWN
            }
            gestureListener.onThreeFingerSwipe(swipe)
        }
    }

    private fun anchor(event: MotionEvent) {
        anchorX = centre(event, event::getX)
        anchorY = centre(event, event::getY)
        anchored = true
    }

    private fun centre(event: MotionEvent, coordinate: (Int) -> Float): Float {
        var sum = 0f
        for (i in 0 until event.pointerCount) {
            sum += coordinate(i)
        }
        return sum / event.pointerCount
    }
}
