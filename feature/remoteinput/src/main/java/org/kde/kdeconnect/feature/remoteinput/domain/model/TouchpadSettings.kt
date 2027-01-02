/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

data class TouchpadSettings(
    /** The button that each tap presses, or null if it does nothing. */
    val oneFingerTap: MouseButton? = MouseButton.Left,
    val twoFingerTap: MouseButton? = MouseButton.Right,
    val threeFingerTap: MouseButton? = MouseButton.Middle,
    val pointerSpeed: Float = 1f,
    val acceleration: PointerAcceleration = PointerAcceleration.Medium,
    val isScrollReversed: Boolean = false,
    /** From 0 to 100. */
    val scrollSensitivity: Int = 100,
    /** A second tap that moves drags. Otherwise, a long press does. */
    val dragsWithDoubleTap: Boolean = true,
    val showsMouseButtons: Boolean = true,
    val showsKeyboard: Boolean = false,
    val movesWithGyroscope: Boolean = false,
    /** From 0 to 100. */
    val gyroscopeSensitivity: Int = 100,
)
