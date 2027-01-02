/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScreenChromeRegistryTest {

    private val registry = ScreenChromeRegistry()
    private val first = ScreenChrome(title = "First")
    private val second = ScreenChrome(title = "Second")

    @Test
    fun twoScreensDoNotMixDuringATransition() {
        registry.register("a", first)
        registry.register("b", second)
        registry.unregister("a", first)
        assertNull(registry["a"])
        assertEquals(second, registry["b"])
    }

    @Test
    fun aLateCleanupKeepsTheNewChrome() {
        registry.register("a", first)
        registry.register("a", second)
        registry.unregister("a", first)
        assertEquals(second, registry["a"])
    }
}
