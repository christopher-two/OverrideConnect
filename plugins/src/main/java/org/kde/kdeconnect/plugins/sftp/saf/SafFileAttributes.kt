/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import androidx.documentfile.provider.DocumentFile
import java.nio.file.attribute.FileTime
import java.nio.file.attribute.GroupPrincipal
import java.nio.file.attribute.PosixFileAttributes
import java.nio.file.attribute.PosixFilePermission
import java.nio.file.attribute.UserPrincipal

/** Only the date of the last change is known. */
internal class SafFileAttributes(private val documentFile: DocumentFile) : PosixFileAttributes {
    override fun lastModifiedTime(): FileTime = FileTime.fromMillis(documentFile.lastModified())
    override fun lastAccessTime(): FileTime = lastModifiedTime()
    override fun creationTime(): FileTime = lastModifiedTime()
    override fun size(): Long = documentFile.length()
    override fun fileKey(): Any? = null
    override fun isDirectory(): Boolean = documentFile.isDirectory
    override fun isRegularFile(): Boolean = documentFile.isFile
    override fun isSymbolicLink(): Boolean = false
    override fun isOther(): Boolean = false
    override fun owner(): UserPrincipal? = null
    override fun group(): GroupPrincipal? = null
    override fun permissions(): Set<PosixFilePermission> = SAF_PERMISSIONS
}
