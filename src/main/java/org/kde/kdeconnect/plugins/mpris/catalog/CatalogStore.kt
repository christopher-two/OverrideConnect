/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import org.kde.kdeconnect.helpers.DefaultPreferences

/** Six months, as long as the service's terms let anything that came from it be kept. */
private const val PICK_LIFETIME_MS = 180L * 24 * 60 * 60 * 1000

/**
 * What the user chose about films and series: whether titles may be sent to be looked up, which is
 * off until they allow it, and what they said some titles are.
 */
object CatalogStore {
    const val KEY = "mpris_catalog_enabled"

    /** Goes up with every change, so that what is on screen reads the choices again. */
    var version by mutableIntStateOf(0)
        private set

    private fun picks(context: Context): SharedPreferences =
        context.getSharedPreferences("mpris_catalog_picks", Context.MODE_PRIVATE)

    /** Null while the user hasn't been asked, or hasn't answered. */
    fun allowed(context: Context): Boolean? {
        val preferences = DefaultPreferences.get(context)
        return if (preferences.contains(KEY)) preferences.getBoolean(KEY, false) else null
    }

    fun allow(context: Context, allowed: Boolean) {
        DefaultPreferences.get(context).edit { putBoolean(KEY, allowed) }
        version++
    }

    fun pick(context: Context, key: String): Pick? {
        val parts = picks(context).getString(key, null)?.split(':') ?: return null
        if (parts.size != 5) return null
        val saved = parts[4].toLongOrNull() ?: return null
        if (System.currentTimeMillis() - saved > PICK_LIFETIME_MS) return null
        return Pick(
            series = parts[0] == "tv",
            id = parts[1].toIntOrNull() ?: return null,
            season = parts[2].toIntOrNull() ?: 0,
            episode = parts[3].toIntOrNull() ?: 0,
        )
    }

    fun remember(context: Context, key: String, pick: Pick) {
        val kind = if (pick.series) "tv" else "movie"
        picks(context).edit {
            putString(key, "$kind:${pick.id}:${pick.season}:${pick.episode}:${System.currentTimeMillis()}")
        }
        version++
    }
}
