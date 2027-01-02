/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import android.provider.DocumentsProvider
import java.io.File
import java.io.FileNotFoundException

/** The folder that the user shares. The id of each document is its path. */
class FakeDocumentsProvider : DocumentsProvider() {

    override fun onCreate(): Boolean = true

    override fun queryRoots(projection: Array<String>?): Cursor = MatrixCursor(arrayOf("root_id"))

    override fun queryDocument(documentId: String, projection: Array<String>?): Cursor =
        MatrixCursor(projection ?: COLUMNS).apply {
            val file = File(documentId)
            if (file.exists()) addDocument(file)
        }

    override fun queryChildDocuments(parentDocumentId: String, projection: Array<String>?, sortOrder: String?): Cursor =
        MatrixCursor(projection ?: COLUMNS).apply {
            File(parentDocumentId).listFiles().orEmpty().sorted().forEach { addDocument(it) }
        }

    private fun MatrixCursor.addDocument(file: File) {
        addRow(
            columnNames.map { column ->
                when (column) {
                    Document.COLUMN_DOCUMENT_ID -> file.path
                    Document.COLUMN_DISPLAY_NAME -> file.name
                    Document.COLUMN_MIME_TYPE -> if (file.isDirectory) Document.MIME_TYPE_DIR else "text/plain"
                    Document.COLUMN_SIZE -> file.length()
                    Document.COLUMN_LAST_MODIFIED -> file.lastModified()
                    Document.COLUMN_FLAGS -> Document.FLAG_SUPPORTS_WRITE or Document.FLAG_SUPPORTS_DELETE or
                        Document.FLAG_DIR_SUPPORTS_CREATE
                    else -> null
                }
            },
        )
    }

    override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean =
        documentId.startsWith("$parentDocumentId/")

    override fun createDocument(parentDocumentId: String, mimeType: String?, displayName: String): String {
        val file = File(parentDocumentId, displayName)
        if (mimeType == Document.MIME_TYPE_DIR) file.mkdir() else file.createNewFile()
        return file.path
    }

    override fun renameDocument(documentId: String, displayName: String): String =
        rename(documentId, File(File(documentId).parentFile, displayName))

    override fun moveDocument(
        sourceDocumentId: String,
        sourceParentDocumentId: String,
        targetParentDocumentId: String,
    ): String = rename(sourceDocumentId, File(targetParentDocumentId, File(sourceDocumentId).name))

    private fun rename(documentId: String, target: File): String {
        if (!File(documentId).renameTo(target)) throw FileNotFoundException(documentId)
        return target.path
    }

    override fun deleteDocument(documentId: String) {
        if (!File(documentId).deleteRecursively()) throw FileNotFoundException(documentId)
    }

    override fun openDocument(documentId: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor =
        ParcelFileDescriptor.open(File(documentId), ParcelFileDescriptor.parseMode(mode))

    private companion object {
        val COLUMNS = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_SIZE,
            Document.COLUMN_LAST_MODIFIED,
            Document.COLUMN_FLAGS,
        )
    }
}
