/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.disk.DiskCache
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import java.io.IOException

/** Reads [DeviceAlbumArt] from the disk cache. Prevents Coil from interpreting file:// urls as local files. */
internal class DeviceAlbumArtFetcher(private val url: String, private val diskCache: DiskCache) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val snapshot = diskCache.openSnapshot(url) ?: throw IOException("Album art not in the disk cache: $url")
        return SourceFetchResult(
            source = ImageSource(snapshot.data, diskCache.fileSystem, url, snapshot),
            mimeType = null,
            dataSource = DataSource.DISK,
        )
    }

}
