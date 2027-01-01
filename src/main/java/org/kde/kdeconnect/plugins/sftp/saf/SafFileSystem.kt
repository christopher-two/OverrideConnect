/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.apache.sshd.common.file.util.BaseFileSystem
import java.nio.file.attribute.UserPrincipalLookupService
import java.nio.file.spi.FileSystemProvider

internal class SafFileSystem(
    fileSystemProvider: FileSystemProvider,
    private val roots: SafRoots,
    private val context: Context,
) : BaseFileSystem<SafPath>(fileSystemProvider) {
    override fun close() {
        throw UnsupportedOperationException("SAF does not support closing")
    }

    override fun isOpen(): Boolean = true

    override fun supportedFileAttributeViews(): Set<String> = setOf("basic", "posix")

    override fun getUserPrincipalLookupService(): UserPrincipalLookupService {
        throw UnsupportedOperationException("SAF does not support user principal lookup")
    }

    override fun create(root: String?, names: List<String>): SafPath = SafPath(this, findUri(names), root, names)

    private fun findUri(names: List<String>): Uri? {
        val rootUri = roots.folders[names.firstOrNull()] ?: return null
        if (names.size == 1) return rootUri
        val rootFolder = DocumentFile.fromTreeUri(context, rootUri)
        return names.drop(1).fold(rootFolder) { folder, name -> folder?.findFile(name) }?.uri
    }
}
