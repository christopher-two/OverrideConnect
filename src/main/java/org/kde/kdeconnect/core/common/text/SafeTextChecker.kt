/*
 * SPDX-FileCopyrightText: 2021 Daniel Weigl <DanielWeigl@gmx.at>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.text

/**
 * Tells whether a text can be sent without asking: nothing that could harm the computer that it's written in, such as
 * a command.
 */
class SafeTextChecker(private val safeChars: String, private val maxLength: Int) {

    fun isSafe(text: String): Boolean = text.length <= maxLength && text.all { it in safeChars }
}
