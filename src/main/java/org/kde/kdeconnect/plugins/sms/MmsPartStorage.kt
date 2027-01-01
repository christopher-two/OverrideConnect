/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream

/** Opens the files that the phone keeps for the parts of the MMS. */
internal class MmsPartStorage(private val context: Context) {

    fun uriOf(partId: Long): Uri = ContentUris.withAppendedId(MessagesUri.mmsParts, partId)

    @Throws(IOException::class)
    fun open(partId: Long): InputStream {
        val uri = uriOf(partId)
        return context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException("$uri can't be opened")
    }

    /**
     * Get a text part of an MMS message
     * Original implementation from https://stackoverflow.com/a/6446831/3723163
     */
    @Throws(IOException::class)
    fun readText(partId: Long): String = open(partId).use { it.reader(Charsets.UTF_8).readText() }

    @Throws(IOException::class)
    fun readBytes(partId: Long): ByteArray = open(partId).use(InputStream::readBytes)
}
