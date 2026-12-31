/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.lyrics

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Whether the user has agreed to have lyrics looked up. Off until they turn it on, because looking
 * them up tells an outside service what is being listened to.
 */
object LyricsConsent {
    const val KEY = "mpris_lyrics_enabled"

    fun set(preferences: SharedPreferences, enabled: Boolean) = preferences.edit { putBoolean(KEY, enabled) }
}
