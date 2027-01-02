/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.picture

import android.content.Context
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap

/** Pictures are only kept in memory, as some services limit how long they may be stored. */
class RemotePictureLoaderImpl(private val context: Context) : RemotePictureLoader {

    private val imageLoader by lazy {
        ImageLoader.Builder(context).diskCachePolicy(CachePolicy.DISABLED).build()
    }

    override suspend fun load(url: String): Picture? {
        val request = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        return (imageLoader.execute(request) as? SuccessResult)?.image?.toBitmap()?.let(::BitmapPicture)
    }
}
