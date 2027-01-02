/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import android.view.MotionEvent
import androidx.test.core.app.ApplicationProvider
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.PointerAcceleration
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.TouchpadSettings
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class TouchpadGesturesTest {

    private val inputs = mutableListOf<RemoteInput>()
    private val pointerTaken = mutableListOf<Boolean>()
    private val gestures = TouchpadGestures(
        context = ApplicationProvider.getApplicationContext(),
        dpi = 240f,
        swipeDistance = 100f,
        onInput = { inputs += it },
        onPointerTaken = { pointerTaken += it },
        onHapticFeedback = {},
    ).apply { settings = TouchpadSettings(acceleration = PointerAcceleration.None) }

    private fun send(action: Int, x: Float, y: Float, time: Long, downTime: Long = 0) {
        val event = MotionEvent.obtain(downTime, time, action, x, y, 0)
        gestures.onTouchEvent(event)
        event.recycle()
    }

    private fun tap(time: Long) {
        send(MotionEvent.ACTION_DOWN, 50f, 50f, time, time)
        send(MotionEvent.ACTION_UP, 50f, 50f, time + 20, time)
    }

    private fun settle() = ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS)

    @Test
    fun aFingerMovesThePointer() {
        send(MotionEvent.ACTION_DOWN, 10f, 10f, 0)
        send(MotionEvent.ACTION_MOVE, 60f, 30f, 16)
        send(MotionEvent.ACTION_MOVE, 65f, 30f, 32)
        send(MotionEvent.ACTION_UP, 65f, 30f, 48)
        assertEquals(listOf(RemoteInput.Move(50f, 20f), RemoteInput.Move(5f, 0f)), inputs)
        assertEquals(listOf(true, true, true, false), pointerTaken)
    }

    @Test
    fun aTapPressesTheButtonThatIsSet() {
        tap(0)
        settle()
        gestures.settings = gestures.settings.copy(oneFingerTap = MouseButton.Middle)
        tap(2_000)
        settle()
        gestures.settings = gestures.settings.copy(oneFingerTap = null)
        tap(4_000)
        settle()
        assertEquals(listOf(RemoteInput.Click(MouseButton.Left), RemoteInput.Click(MouseButton.Middle)), inputs)
    }

    @Test
    fun twoTapsAreADoubleClick() {
        tap(0)
        tap(100)
        settle()
        assertEquals(listOf<RemoteInput>(RemoteInput.DoubleClick), inputs)
    }

    @Test
    fun theSecondTapCanDrag() {
        tap(0)
        send(MotionEvent.ACTION_DOWN, 50f, 50f, 100, 100)
        send(MotionEvent.ACTION_MOVE, 80f, 50f, 116, 100)
        send(MotionEvent.ACTION_MOVE, 90f, 50f, 132, 100)
        send(MotionEvent.ACTION_UP, 90f, 50f, 148, 100)
        settle()
        assertEquals(listOf(RemoteInput.Hold, RemoteInput.Move(10f, 0f), RemoteInput.Release), inputs)
    }

    @Test
    fun aLongPressDragsUntilTheNextClick() {
        gestures.settings = gestures.settings.copy(dragsWithDoubleTap = false)
        send(MotionEvent.ACTION_DOWN, 50f, 50f, 0)
        settle()
        send(MotionEvent.ACTION_UP, 50f, 50f, 1_000)
        gestures.click(MouseButton.Left)
        gestures.click(MouseButton.Left)
        assertEquals(listOf(RemoteInput.Hold, RemoteInput.Release, RemoteInput.Click(MouseButton.Left)), inputs)
    }

    @Test
    fun theWheelScrollsOnceThereIsEnough() {
        gestures.onWheel(0f, 2f)
        assertEquals(emptyList<RemoteInput>(), inputs)
        gestures.onWheel(0f, 1f)
        assertEquals(listOf<RemoteInput>(RemoteInput.Scroll(0.0, 3.0)), inputs)
    }
}
