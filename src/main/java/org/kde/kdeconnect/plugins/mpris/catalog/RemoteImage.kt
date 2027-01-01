/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.BuildConfig

private var loader: ImageLoader? = null

/** Pictures are only kept in memory: the service's terms limit how long they may be stored. */
private fun loader(context: Context): ImageLoader =
    loader ?: ImageLoader.Builder(context.applicationContext).diskCachePolicy(CachePolicy.DISABLED).build()
        .also { loader = it }

/** The address of a picture, at one of the widths the server offers. */
internal fun pictureUrl(path: String?, width: Int): String? =
    path?.let { "${BuildConfig.TMDB_IMAGE_URL}/w$width$it" }

@Composable
internal fun rememberPicture(url: String?): Bitmap? {
    val context = LocalContext.current
    val picture by produceState<Bitmap?>(null, url) {
        value = null
        if (url == null) return@produceState
        val request = ImageRequest.Builder(context).data(url).allowHardware(false).build()
        value = (loader(context).execute(request) as? SuccessResult)?.image?.toBitmap()
    }
    return picture
}

/** A picture from the service, or a film's icon on the theme's color until there is one. */
@Composable
internal fun RemoteImage(url: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val picture = rememberPicture(url)
    val colors = MaterialTheme.colorScheme
    Box(modifier.background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        if (picture != null) {
            Image(picture.asImageBitmap(), null, Modifier.matchParentSize(), contentScale = contentScale)
        } else {
            Icon(AppIcons.Movie, null, Modifier.size(24.dp), tint = colors.onSurfaceVariant)
        }
    }
}
