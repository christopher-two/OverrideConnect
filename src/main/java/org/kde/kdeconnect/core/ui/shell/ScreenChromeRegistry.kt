/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf

/** The chrome of each screen on show. During a transition there are two, so each has its owner. */
@Stable
class ScreenChromeRegistry {

    private val chromes = mutableStateMapOf<Any, ScreenChrome>()

    operator fun get(owner: Any): ScreenChrome? = chromes[owner]

    fun register(owner: Any, chrome: ScreenChrome) {
        chromes[owner] = chrome
    }

    /** Does nothing if [owner] has registered another chrome since. */
    fun unregister(owner: Any, chrome: ScreenChrome) {
        if (chromes[owner] === chrome) chromes.remove(owner)
    }
}
