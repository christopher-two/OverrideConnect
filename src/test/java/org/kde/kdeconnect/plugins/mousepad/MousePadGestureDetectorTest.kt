/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.plugins.mousepad.MousePadGestureDetector.Swipe
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MousePadGestureDetectorTest {

    private val gestures = mutableListOf<String>()
    private val detector = MousePadGestureDetector(
        object : MousePadGestureDetector.OnGestureListener {
            override fun onTripleFingerTap(ev: MotionEvent) = gestures.add("tap3")
            override fun onDoubleFingerTap(ev: MotionEvent) = gestures.add("tap2")
            override fun onThreeFingerSwipe(swipe: Swipe) {
                gestures.add(swipe.name)
            }
        },
        100f,
    )

    /** Sends one event with [fingers] side by side, all shifted by ([dx], [dy]). */
    private fun send(action: Int, fingers: Int, time: Long, dx: Float = 0f, dy: Float = 0f): Boolean {
        val properties = Array(fingers) { MotionEvent.PointerProperties().apply { id = it } }
        val coords = Array(fingers) {
            MotionEvent.PointerCoords().apply {
                x = 200f + it * 100f + dx
                y = 500f + dy
            }
        }
        val actionWithIndex = if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
            action or ((fingers - 1) shl MotionEvent.ACTION_POINTER_INDEX_SHIFT)
        } else {
            action
        }
        val event = MotionEvent.obtain(0L, time, actionWithIndex, fingers, properties, coords, 0, 0, 1f, 1f, 0, 0, 0, 0)
        return detector.onTouchEvent(event).also { event.recycle() }
    }

    private fun putDown(fingers: Int) {
        send(MotionEvent.ACTION_DOWN, 1, 0)
        for (count in 2..fingers) send(MotionEvent.ACTION_POINTER_DOWN, count, count.toLong())
    }

    private fun lift(fingers: Int, time: Long, dx: Float = 0f, dy: Float = 0f) {
        for (count in fingers downTo 2) send(MotionEvent.ACTION_POINTER_UP, count, time, dx, dy)
        send(MotionEvent.ACTION_UP, 1, time, dx, dy)
    }

    private fun swipe(dx: Float, dy: Float) {
        putDown(3)
        for (step in 1..4) send(MotionEvent.ACTION_MOVE, 3, 10L * step, dx * step / 4, dy * step / 4)
        lift(3, 50, dx, dy)
    }

    @Test
    fun swipesInEveryDirectionFireOnceAndNeverClick() {
        swipe(0f, -300f)
        swipe(0f, 300f)
        swipe(-300f, 20f)
        swipe(300f, -20f)
        assertEquals(listOf("UP", "DOWN", "LEFT", "RIGHT"), gestures)
    }

    @Test
    fun shortThreeFingerDragIsNeitherSwipeNorTap() {
        swipe(0f, -60f)
        assertTrue(gestures.isEmpty())
    }

    @Test
    fun tapsStillWork() {
        putDown(3)
        lift(3, 60)
        putDown(2)
        lift(2, 60)
        assertEquals(listOf("tap3", "tap2"), gestures)
    }

    @Test
    fun onlyThreeFingerGesturesTakeTheMovementAway() {
        putDown(2)
        assertFalse(send(MotionEvent.ACTION_MOVE, 2, 20, 0f, -200f))
        lift(2, 900)
        putDown(3)
        assertTrue(send(MotionEvent.ACTION_MOVE, 3, 20, 0f, -10f))
    }
}
