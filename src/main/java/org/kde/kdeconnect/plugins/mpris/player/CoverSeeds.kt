/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import com.materialkolor.ktx.themeColorOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SAMPLE_SIZE = 112

/**
 * The color each cover's theme grows from. They are remembered by the cover's address, so that the
 * player can open already wearing them instead of changing color once it is on screen.
 */
object CoverSeeds {
    private val seeds = LruCache<String, Color>(24)

    /** The color already found for this cover, if any. */
    fun peek(albumArtUrl: String): Color? = seeds.get(albumArtUrl)

    /** Looks for the color of [cover], and returns null when the image has no color to speak of. */
    suspend fun find(albumArtUrl: String, cover: Bitmap): Color? = withContext(Dispatchers.Default) {
        val sample = cover.scale(minOf(cover.width, SAMPLE_SIZE), minOf(cover.height, SAMPLE_SIZE))
        sample.asImageBitmap().themeColorOrNull()?.also { seeds.put(albumArtUrl, it) }
    }
}
