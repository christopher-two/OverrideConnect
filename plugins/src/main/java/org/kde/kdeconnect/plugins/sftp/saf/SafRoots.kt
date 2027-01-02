/*
 * SPDX-FileCopyrightText: 2018 Erik Duisters <e.duisters1@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import org.kde.kdeconnect.plugins.sftp.StorageInfo

/** The folders at the root of the file system, by their name. */
internal class SafRoots {

    /** The server reads it from its own threads. */
    @Volatile
    var folders: Map<String, Uri> = emptyMap()
        private set

    fun add(storageInfoList: List<StorageInfo>) {
        val (supported, unsupported) = storageInfoList.partition { it.uri.scheme == ContentResolver.SCHEME_CONTENT }
        if (unsupported.isNotEmpty()) {
            Log.e(TAG, "Unsupported storage URI type: $unsupported")
        }
        folders = folders + supported.associate { it.displayName to it.uri }
    }

    private companion object {
        const val TAG = "SafRoots"
    }
}
