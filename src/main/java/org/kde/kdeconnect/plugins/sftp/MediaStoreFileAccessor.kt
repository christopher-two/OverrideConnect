/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import org.apache.sshd.sftp.server.FileHandle
import org.apache.sshd.sftp.server.SftpFileSystemAccessor
import org.apache.sshd.sftp.server.SftpSubsystemProxy
import org.kde.kdeconnect.core.common.files.MediaScanner
import org.kde.kdeconnect.plugins.sftp.saf.SafPath
import java.nio.channels.Channel
import java.nio.channels.SeekableByteChannel
import java.nio.file.CopyOption
import java.nio.file.OpenOption
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.FileAttribute

/** Tells the gallery and the rest of the apps about what the computer changes in the phone. */
internal class MediaStoreFileAccessor(private val context: Context) : SftpFileSystemAccessor {

    override fun openFile(
        subsystem: SftpSubsystemProxy?,
        fileHandle: FileHandle?,
        file: Path?,
        handle: String?,
        options: MutableSet<out OpenOption>?,
        vararg attrs: FileAttribute<*>?
    ): SeekableByteChannel {
        if (file is SafPath) {
            return file.fileSystem.provider().newByteChannel(file, options, *attrs)
        }
        return super.openFile(subsystem, fileHandle, file, handle, options, *attrs)
    }

    override fun removeFile(
        subsystem: SftpSubsystemProxy?,
        path: Path?,
        isDirectory: Boolean
    ) {
        super.removeFile(subsystem, path, isDirectory)
        path?.let { notifyMediaStore(it) }
    }

    override fun copyFile(
        subsystem: SftpSubsystemProxy?,
        src: Path?,
        dst: Path?,
        opts: MutableCollection<CopyOption>?
    ) {
        super.copyFile(subsystem, src, dst, opts)
        dst?.let { notifyMediaStore(it) }
    }

    override fun renameFile(
        subsystem: SftpSubsystemProxy?,
        oldPath: Path?,
        newPath: Path?,
        opts: MutableCollection<CopyOption>?
    ) {
        super.renameFile(subsystem, oldPath, newPath, opts)
        oldPath?.let { notifyMediaStore(it) }
        newPath?.let { notifyMediaStore(it) }
    }

    override fun createLink(
        subsystem: SftpSubsystemProxy?,
        link: Path?,
        existing: Path?,
        symLink: Boolean
    ) {
        super.createLink(subsystem, link, existing, symLink)
        link?.let { notifyMediaStore(it) }
        existing?.let { notifyMediaStore(it) }
    }

    override fun closeFile(
        subsystem: SftpSubsystemProxy?,
        fileHandle: FileHandle?,
        file: Path?,
        handle: String?,
        channel: Channel?,
        options: MutableSet<out OpenOption>?
    ) {
        super.closeFile(subsystem, fileHandle, file, handle, channel, options)
        if (options?.contains(StandardOpenOption.WRITE) == true) {
            file?.let { notifyMediaStore(it) }
        }
    }

    private fun notifyMediaStore(path: Path) {
        try {
            MediaScanner.indexFile(context, path.toUri().toString().toUri())
        } catch (e: Exception) {
            // The file has already been changed, which is what the computer asked for
            Log.w(TAG, "Failed to notify media store: $path", e)
        }
    }

    private companion object {
        const val TAG = "MediaStoreFileAccessor"
    }
}
