/*
 * SPDX-FileCopyrightText: 2018 Nicolas Fella <nicolas.fella@gmx.de>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mprisreceiver

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

/**
 * Immutable snapshot of the current album art. Updated on the main thread but read from
 * other threads, so it is swapped as a whole to keep the url and bitmap consistent.
 */
class SharedAlbumArt(
    val hash: Long,
    val bitmap: Bitmap,
    val url: String,
    val album: String?,
    val artist: String?,
) {
    /**
     * Get the art as a JPG image serialized into a bytearray.
     */
    fun toJpeg(): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        return stream.toByteArray()
    }
}
