/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor

/** What the resolver of Robolectric talks to. It makes the kind of queries that a DocumentsProvider rejects since Android 8. */
class FakeDocumentsAccess : ContentProvider() {
    private val documents = FakeDocumentsProvider()

    override fun attachInfo(context: Context, info: ProviderInfo) {
        super.attachInfo(context, info)
        documents.attachInfo(context, info)
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?,
    ): Cursor? = documents.query(uri, projection, null, null)

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? = documents.call(method, arg, extras)

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? = documents.openFile(uri, mode)

    override fun getType(uri: Uri): String? = documents.getType(uri)

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0
}
