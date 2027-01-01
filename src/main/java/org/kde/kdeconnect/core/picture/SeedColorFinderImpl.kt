/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.picture

import androidx.collection.LruCache
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.scale
import com.materialkolor.ktx.themeColorOrNull
import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers

class SeedColorFinderImpl(private val dispatchers: AppDispatchers) : SeedColorFinder {

    private val seeds = LruCache<String, Int>(MAX_SEEDS)

    override fun peek(key: String): Int? = seeds[key]

    override suspend fun find(key: String, picture: Picture): Int? {
        seeds[key]?.let { return it }
        val bitmap = (picture as? BitmapPicture)?.bitmap ?: return null
        return withContext(dispatchers.io) {
            val sample = bitmap.scale(minOf(bitmap.width, SAMPLE_SIZE), minOf(bitmap.height, SAMPLE_SIZE))
            sample.asImageBitmap().themeColorOrNull()?.toArgb()?.also { seeds.put(key, it) }
        }
    }

    private companion object {
        const val MAX_SEEDS = 24

        /** The color doesn't change with more pixels than these, and looking for it takes longer. */
        const val SAMPLE_SIZE = 112
    }
}
