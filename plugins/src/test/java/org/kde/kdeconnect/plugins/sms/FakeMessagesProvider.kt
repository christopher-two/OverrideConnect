/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri

/** The messages of the phone, kept in memory. It serves each of the addresses that Android uses for them. */
class FakeMessagesProvider : ContentProvider() {

    private lateinit var database: SQLiteDatabase

    override fun onCreate(): Boolean {
        database = SQLiteDatabase.create(null)
        database.execSQL("CREATE TABLE sms (_id INTEGER, address TEXT, body TEXT, date INTEGER, type INTEGER, read INTEGER, thread_id INTEGER, sub_id INTEGER)")
        database.execSQL("CREATE TABLE mms (_id INTEGER, thread_id INTEGER, date INTEGER, read INTEGER, text_only INTEGER, msg_box INTEGER, sub_id INTEGER)")
        database.execSQL("CREATE TABLE part (_id INTEGER, mid INTEGER, _data TEXT, ct TEXT, text TEXT, chset INTEGER)")
        database.execSQL("CREATE TABLE threads (_id INTEGER, date INTEGER)")
        return true
    }

    private fun table(uri: Uri) = when {
        uri.authority == "sms" -> "sms"
        uri.authority == "mms-sms" -> "threads"
        uri.pathSegments.firstOrNull() == "part" -> "part"
        else -> "mms"
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor = database.query(table(uri), projection, selection, selectionArgs, null, null, sortOrder)

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        database.insertOrThrow(table(uri), null, values)
        return uri
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0

    override fun getType(uri: Uri): String? = null
}
