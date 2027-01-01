/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import java.io.FileNotFoundException
import java.io.IOException

/** Copies, moves and renames files and folders. */
internal class SafFileMover(private val context: Context, private val fileOpener: SafFileOpener) {

    @Throws(IOException::class)
    fun copy(source: SafPath, target: SafPath) {
        val sourceUri = source.requireDocumentFile(context).uri
        fileOpener.create(target, failWhenExists = false)
        val targetUri = target.requireDocumentFile(context).uri

        val resolver = context.contentResolver
        resolver.openOutputStream(targetUri)?.use { output ->
            resolver.openInputStream(sourceUri)?.use { input -> input.copyTo(output) }
        }
    }

    @Throws(IOException::class)
    fun move(source: SafPath, target: SafPath) {
        val sourceUri = source.requireDocumentFile(context).uri
        val sourceParentUri = parentUriOf(source)
        val targetParentUri = parentUriOf(target)

        // 1. If dest parent is the same as source parent, rename the file
        if (sourceParentUri == targetParentUri) {
            val newUri = rename(sourceUri, target.getNames().last())
            if (newUri != null) {
                source.safUri = newUri
                return
            }
        }

        // 2. If source and dest are in the same tree, move the file
        if (DocumentsContract.getTreeDocumentId(sourceParentUri) == DocumentsContract.getTreeDocumentId(targetParentUri)) {
            source.safUri = DocumentsContract.moveDocument(
                context.contentResolver,
                sourceUri,
                sourceParentUri,
                targetParentUri,
            ) ?: throw IOException("Failed to move $source to $target")
            return
        }

        // 3. Else copy and delete the file
        copy(source, target)
        if (!source.requireDocumentFile(context).delete()) {
            throw IOException("Failed to delete $source")
        }
    }

    private fun parentUriOf(path: SafPath): Uri =
        path.parent?.getDocumentFile(context)?.uri ?: throw IOException("Parent directory does not exist")

    /** Null if it can't be renamed. It can still be moved. */
    private fun rename(uri: Uri, name: String): Uri? = try {
        DocumentsContract.renameDocument(context.contentResolver, uri, name)
    } catch (e: FileNotFoundException) {
        Log.w(TAG, "Renaming $uri isn't possible", e)
        null
    }

    private companion object {
        const val TAG = "SafFileMover"
    }
}
