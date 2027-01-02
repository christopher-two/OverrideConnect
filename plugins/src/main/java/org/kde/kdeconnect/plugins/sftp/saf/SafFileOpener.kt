/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import android.os.ParcelFileDescriptor
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.FileAlreadyExistsException // Not the one of Kotlin, they are different
import java.nio.file.Files
import java.nio.file.OpenOption
import java.nio.file.StandardOpenOption

/** Creates and opens files. */
internal class SafFileOpener(private val context: Context) {

    /**
     * @see org.apache.sshd.sftp.server.FileHandle.getOpenOptions
     */
    @Throws(IOException::class)
    fun open(path: SafPath, options: Set<OpenOption>): FileChannel {
        val isRead = StandardOpenOption.READ in options
        val isWrite = StandardOpenOption.WRITE in options
        require(!isRead || !isWrite) { "Cannot open a file for both reading and writing" }
        if (!isRead && !isWrite) throw IOException("Opening $path with $options is not supported")

        if (StandardOpenOption.CREATE_NEW in options || StandardOpenOption.CREATE in options) {
            create(path, failWhenExists = StandardOpenOption.CREATE_NEW in options)
        }
        return if (isRead) {
            ParcelFileDescriptor.AutoCloseInputStream(openDescriptor(path, "r")).channel
        } else {
            ParcelFileDescriptor.AutoCloseOutputStream(openDescriptor(path, writeModeOf(options))).channel
        }
    }

    @Throws(IOException::class)
    fun create(path: SafPath, failWhenExists: Boolean) {
        if (path.isRoot()) {
            throw IOException("Cannot create root directory")
        }
        if (failWhenExists && Files.exists(path)) {
            throw FileAlreadyExistsException(path.toString())
        }
        val parent = path.parent?.getDocumentFile(context) ?: throw IOException("Parent directory does not exist")
        val documentFile = parent.createFile(Files.probeContentType(path), path.getNames().last())
            ?: throw IOException("Failed to create $path")
        path.safUri = documentFile.uri
    }

    private fun openDescriptor(path: SafPath, mode: String): ParcelFileDescriptor {
        val uri = path.requireDocumentFile(context).uri
        return context.contentResolver.openFileDescriptor(uri, mode) ?: throw FileNotFoundException("$uri can't be opened")
    }

    private fun writeModeOf(options: Set<OpenOption>): String = when {
        StandardOpenOption.APPEND in options -> "wa"
        StandardOpenOption.TRUNCATE_EXISTING in options -> "wt"
        else -> "w"
    }
}
