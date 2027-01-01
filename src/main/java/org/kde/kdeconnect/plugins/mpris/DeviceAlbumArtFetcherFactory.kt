/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import coil3.ImageLoader
import coil3.fetch.Fetcher
import coil3.request.Options

/** Tells Coil how to read the covers that came from a device. */
internal class DeviceAlbumArtFetcherFactory : Fetcher.Factory<DeviceAlbumArt> {
    override fun create(data: DeviceAlbumArt, options: Options, imageLoader: ImageLoader): Fetcher? =
        imageLoader.diskCache?.let { DeviceAlbumArtFetcher(data.url, it) }
}
