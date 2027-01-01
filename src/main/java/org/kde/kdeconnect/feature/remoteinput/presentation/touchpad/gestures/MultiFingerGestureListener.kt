/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

interface MultiFingerGestureListener {
    fun onTwoFingerTap()
    fun onThreeFingerTap()
    fun onThreeFingerSwipe(direction: SwipeDirection)
}
