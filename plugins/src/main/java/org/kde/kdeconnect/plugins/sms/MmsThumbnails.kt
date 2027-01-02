/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.ThumbnailUtils
import android.os.Build
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.IOException

/** Creates the small pictures that the computer shows for the files of a message, encoded in Base64. */
internal class MmsThumbnails(private val context: Context, private val partStorage: MmsPartStorage) {

    /** Null if it can't be read. */
    fun ofImage(partId: Long): String? {
        val thumbnail = try {
            decodeThumbnail(partId)
        } catch (e: IOException) {
            Log.e(TAG, "Couldn't open the image $partId", e)
            null
        } ?: return null
        return encode(thumbnail).also { thumbnail.recycle() }
    }

    /** Doesn't decode the image at full size, as that of a photo can take more memory than there is. */
    private fun decodeThumbnail(partId: Long): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true } // Only the size, for now
        partStorage.open(partId).use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSizeFor(options.outWidth, options.outHeight)
        val image = partStorage.open(partId).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        return ThumbnailUtils.extractThumbnail(image, WIDTH, HEIGHT, ThumbnailUtils.OPTIONS_RECYCLE_INPUT)
    }

    /** Null if it can't be read, or before Android 8.1. */
    fun ofVideo(partId: Long): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
        // Can't use try-with-resources since MediaMetadataRetriever's close method was only added in API 29
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, partStorage.uriOf(partId))
            val frame = retriever.getScaledFrameAtTime(-1, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, WIDTH, HEIGHT)
                ?: return null
            return encode(frame).also { frame.recycle() }
        } finally {
            retriever.release()
        }
    }

    private fun encode(bitmap: Bitmap): String? {
        val output = ByteArrayOutputStream()
        // The below line is not really compressing to PNG so much as encoding as PNG, since PNG is lossless
        val isEncoded = bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        return if (isEncoded) Base64.encodeToString(output.toByteArray(), Base64.DEFAULT) else null
    }

    internal companion object {
        private const val TAG = "MmsThumbnails"
        private const val WIDTH = 100
        private const val HEIGHT = 100

        /** The largest power of two that an image can be divided by while still covering the thumbnail. */
        fun sampleSizeFor(width: Int, height: Int): Int {
            var sampleSize = 1
            while (width / (sampleSize * 2) >= WIDTH && height / (sampleSize * 2) >= HEIGHT) {
                sampleSize *= 2
            }
            return sampleSize
        }
    }
}
