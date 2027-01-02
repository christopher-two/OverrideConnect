/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

/** A key of the keyboard, as Android describes it. */
data class KeyStroke(
    val keyCode: Int,
    /** The character that it types, with the modifiers applied. 0 if it types none. */
    val unicodeChar: Int = 0,
    /** What is printed on the key. 0 if nothing is. */
    val displayLabel: Int = 0,
    val isAltPressed: Boolean = false,
    val isCtrlPressed: Boolean = false,
    val isShiftPressed: Boolean = false,
    val isMetaPressed: Boolean = false,
)
