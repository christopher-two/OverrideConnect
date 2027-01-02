/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.database.Cursor
import android.provider.Telephony
import android.util.Log

/** Reads the text and the files of a MMS. Each one is a part of it. */
internal class MmsContentReader(private val context: Context) {

    private val partStorage = MmsPartStorage(context)
    private val thumbnails = MmsThumbnails(context, partStorage)

    fun read(messageId: Long): MmsContent {
        var text: String? = null
        val attachments = mutableListOf<Attachment>()
        try {
            context.contentResolver.query(
                MessagesUri.mmsParts,
                arrayOf(
                    Telephony.Mms.Part._ID, // The content ID of this part
                    Telephony.Mms.Part._DATA, // The location in the filesystem of the data
                    Telephony.Mms.Part.CONTENT_TYPE, // The mime type of the data
                    Telephony.Mms.Part.TEXT, // The plain text body of this MMS
                ),
                "${Telephony.Mms.Part.MSG_ID} = ?",
                arrayOf(messageId.toString()),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    if (MimeType.isTypeText(cursor.getString(Telephony.Mms.Part.CONTENT_TYPE).orEmpty())) {
                        text = readText(cursor)
                    } else {
                        readAttachment(cursor)?.let(attachments::add)
                    }
                }
            }
        } catch (e: Exception) {
            // What could be read of the message is better than nothing
            Log.e(TAG, "Error reading the parts of the message $messageId", e)
        }
        return MmsContent(text, attachments)
    }

    private fun readText(part: Cursor): String =
        if (part.getString(Telephony.Mms.Part._DATA) != null) {
            // data != null means the data is on disk. Go get it.
            partStorage.readText(part.getId())
        } else {
            part.getString(Telephony.Mms.Part.TEXT).orEmpty()
        }

    private fun readAttachment(part: Cursor): Attachment? {
        val id = part.getId()
        val mimeType = part.getString(Telephony.Mms.Part.CONTENT_TYPE).orEmpty()
        val fileName = part.getString(Telephony.Mms.Part._DATA)?.substringAfterLast('/') ?: return null
        return when {
            MimeType.isTypeImage(mimeType) -> thumbnails.ofImage(id)?.let { Attachment(id, mimeType, it, fileName) }
            MimeType.isTypeVideo(mimeType) -> thumbnails.ofVideo(id)?.let { Attachment(id, mimeType, it, fileName) }
            MimeType.isTypeAudio(mimeType) -> Attachment(id, mimeType, null, fileName)
            else -> {
                Log.v(TAG, "Unsupported attachment type: $mimeType")
                null
            }
        }
    }

    private fun Cursor.getId(): Long = getLong(getColumnIndexOrThrow(Telephony.Mms.Part._ID))

    private fun Cursor.getString(column: String): String? = getString(getColumnIndexOrThrow(column))

    private companion object {
        const val TAG = "MmsContentReader"
    }
}
