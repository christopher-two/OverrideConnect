/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.collection.LruCache
import androidx.core.content.edit
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.feature.media.data.remote.LrcLibClient
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.repository.LyricsRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.plugins.mpris.MprisPreferences

class LyricsRepositoryImpl(
    private val context: Context,
    private val client: LrcLibClient,
) : LyricsRepository {

    private val preferences: SharedPreferences
        get() = DefaultPreferences.get(context)

    /** They survive leaving the player. */
    private val known = LruCache<SongKey, Lyrics>(MAX_KNOWN)

    override fun observeEnabled(): Flow<Boolean> = preferences.observeKeys(setOf(MprisPreferences.LYRICS_ENABLED))
        .map { preferences.getBoolean(MprisPreferences.LYRICS_ENABLED, false) }

    override fun setEnabled(isEnabled: Boolean) =
        preferences.edit { putBoolean(MprisPreferences.LYRICS_ENABLED, isEnabled) }

    override fun findKnown(song: SongKey): Lyrics? = known[song]

    override suspend fun lookUp(song: SongKey): Lyrics {
        findKnown(song)?.let { return it }
        return try {
            client.findLyrics(song).also { known.put(song, it) }
        } catch (e: IOException) {
            Log.w(TAG, "Could not reach the lyrics service", e)
            Lyrics.Failed
        } catch (e: IllegalArgumentException) {
            // Also covers answers that are not the JSON we expect
            Log.w(TAG, "Unexpected answer from the lyrics service", e)
            Lyrics.Failed
        }
    }

    private companion object {
        const val TAG = "LyricsRepository"
        const val MAX_KNOWN = 40
    }
}
