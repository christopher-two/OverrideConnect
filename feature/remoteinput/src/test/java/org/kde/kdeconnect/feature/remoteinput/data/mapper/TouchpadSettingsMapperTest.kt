/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.mapper

import android.content.Context
import androidx.core.content.edit
import io.mockk.every
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.kde.kdeconnect.core.ui.R as UiR

class TouchpadSettingsMapperTest {

    private val preferences = MockSharedPreference()
    private val context: Context = MockContext.create(preferences) {
        every { getString(any()) } answers { "res${firstArg<Int>()}" }
    }

    @Test
    fun theKeyboardStaysClosedUntilItIsAskedFor() =
        assertFalse(preferences.toTouchpadSettings(context).showsKeyboard)

    @Test
    fun whoeverTurnedTheKeyboardOnKeepsIt() {
        preferences.edit { putBoolean(context.getString(UiR.string.pref_mousepad_show_keyboard), true) }
        assertTrue(preferences.toTouchpadSettings(context).showsKeyboard)
    }
}
