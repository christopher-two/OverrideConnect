/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import androidx.core.content.edit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.MockSharedPreference

class CommandTitlePreferenceTest {
    private val preferences = MockSharedPreference()

    @Test
    fun `the choice made in the language in use wins`() {
        preferences.edit {
            putBoolean(CommandTitlePreference.KEY, true)
            putBoolean(SPANISH_KEY, false)
            putBoolean(TURKISH_KEY, true)
        }

        CommandTitlePreference.restoreTranslated(preferences, language = "es")

        assertFalse(preferences.getBoolean(CommandTitlePreference.KEY, true))
        assertEquals(setOf(CommandTitlePreference.KEY), preferences.all.keys)
    }

    @Test
    fun `one made in another language is only used if there is no other`() {
        preferences.edit { putBoolean(SPANISH_KEY, false) }
        CommandTitlePreference.restoreTranslated(preferences, language = "en")
        assertFalse(preferences.getBoolean(CommandTitlePreference.KEY, true))

        preferences.edit { putBoolean(SPANISH_KEY, true) }
        CommandTitlePreference.restoreTranslated(preferences, language = "en")
        assertFalse(preferences.getBoolean(CommandTitlePreference.KEY, true))
    }

    @Test
    fun `nothing is written when there is nothing to restore`() {
        CommandTitlePreference.restoreTranslated(preferences, language = "es")
        assertTrue(preferences.all.isEmpty())
    }

    private companion object {
        const val SPANISH_KEY = "mostrar_nombre_de_la_orden_como_título"
        const val TURKISH_KEY = "çalıştırılacak_komut_adını_başlık_olarak_ayarla"
    }
}
