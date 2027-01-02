/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.nio.charset.StandardCharsets

/** Names and types for the files that are received. */
object FileNames {
    fun getMimeTypeFromFile(file: String?): String {
        val mime = file?.let {
            val extension = file.substringAfterLast('.')
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        }
        return mime ?: "*/*"
    }

    /**
     * Creates a file with that name, or with a number after it if there is already another. Null if it can't be done.
     *
     * The folder doesn't list the files of other apps, nor does it say that "a.JPG" and "a.jpg" are the same for it, so
     * whether a name is free is only known when using it.
     */
    fun createFile(folder: DocumentFile, filename: String): DocumentFile? = findFreeNames(folder, filename)
        .take(MAX_ATTEMPTS)
        .firstNotNullOfOrNull { folder.createFile("*/*", it) }

    /** The valid names for the file that aren't in the folder, as far as it can be known. */
    fun findFreeNames(folder: DocumentFile, filename: String): Sequence<String> {
        val name = File(filename.trimEnd('.').ifEmpty { "bad_name_file" })
        val extension = if (name.extension.isEmpty()) "" else ".${name.extension}"
        val existingNames = folder.listFiles().mapNotNull { it.name }.toHashSet()
        return generateSequence(0) { it + 1 }
            .map { number -> if (number == 0) "" else " ($number)" }
            .map { suffix -> buildValidFatFilename("${name.nameWithoutExtension}$suffix$extension") }
            .filterNot { it in existingNames }
    }

    private fun buildValidFatFilename(name: String): String {
        val res = StringBuilder(name.length)

        for (c in name) {
            if (isValidFatFilenameChar(c)) {
                res.append(c)
            } else {
                res.append('_')
            }
        }
        // Even though vfat allows 255 UCS-2 chars, we might eventually write to
        // ext4 through a FUSE layer, so use that limit.
        trimFilename(res, 255)
        return res.toString()
    }

    private fun isValidFatFilenameChar(c: Char): Boolean {
        if (c.code in 0x00..0x1f || c.code == 0x7F) {
            return false
        }
        return when (c) {
            '"', '*', '/', ':', '<', '>', '?', '\\', '|' -> false
            else -> true
        }
    }

    private fun trimFilename(res: StringBuilder, maxBytes: Int) {
        var maxBytes = maxBytes
        var raw = res.toString().toByteArray(StandardCharsets.UTF_8)
        if (raw.size > maxBytes) {
            maxBytes -= 3
            while (raw.size > maxBytes) {
                res.deleteCharAt(res.length / 2)
                raw = res.toString().toByteArray(StandardCharsets.UTF_8)
            }
            res.insert(res.length / 2, "...")
        }
    }

    private const val MAX_ATTEMPTS = 100
}
