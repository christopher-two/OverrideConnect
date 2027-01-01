/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

/** Something that the mouse or the keyboard of the other device has to do. */
sealed interface RemoteInput {
    data class Move(val dx: Float, val dy: Float) : RemoteInput
    data class Scroll(val dx: Double, val dy: Double) : RemoteInput
    data class Click(val button: MouseButton) : RemoteInput
    data object DoubleClick : RemoteInput
    /** Presses the left button and leaves it so, until [Release]. */
    data object Hold : RemoteInput
    data object Release : RemoteInput
    data class Press(val key: RemoteKey) : RemoteInput
    data class TypeKey(val stroke: KeyStroke) : RemoteInput
    data class TypeText(val text: String) : RemoteInput
}
