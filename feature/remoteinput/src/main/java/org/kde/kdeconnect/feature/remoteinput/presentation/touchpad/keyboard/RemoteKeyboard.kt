/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.keyboard

import androidx.compose.runtime.Stable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.SoftwareKeyboardController

/** Shows and hides the keyboard of the phone, whose keys go to the other device. */
@Stable
class RemoteKeyboard(
    val focusRequester: FocusRequester,
    private val isShown: () -> Boolean,
    private val isSupported: () -> Boolean,
    private val onUnsupported: () -> Unit,
    private val controller: SoftwareKeyboardController?,
) {
    fun toggle() = ifSupported { if (isShown()) hide() else show() }

    fun show() {
        focusRequester.requestFocus()
        controller?.show()
    }

    fun hide() {
        controller?.hide()
    }

    /** Or else, says that the other device doesn't take text. */
    fun ifSupported(action: () -> Unit) = if (isSupported()) action() else onUnsupported()
}
