/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.apache.sshd.common.file.util.BasePath
import java.net.URI
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException // Not the one of Kotlin, they are different

internal class SafPath(
    fileSystem: SafFileSystem,
    /** Null if it doesn't exist, or if it's the root. */
    var safUri: Uri?,
    root: String?,
    names: List<String>,
) : BasePath<SafPath, SafFileSystem>(fileSystem, root, names) {

    fun getNames(): List<String> = super.names

    override fun toRealPath(vararg options: LinkOption?): SafPath = normalize()

    override fun toUri(): URI = URI.create(safUri.toString())

    fun getDocumentFile(context: Context): DocumentFile? = safUri?.let { DocumentFile.fromTreeUri(context, it) }

    @Throws(NoSuchFileException::class)
    fun requireDocumentFile(context: Context): DocumentFile =
        getDocumentFile(context) ?: throw NoSuchFileException(toString())

    fun isRoot(): Boolean = root == "/" && names.isEmpty()
}
