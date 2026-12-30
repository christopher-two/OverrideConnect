/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import java.io.File
import org.kde.kdeconnect.helpers.DefaultPreferences

object ShareDestination {
    const val PREFERENCE_CUSTOMIZE_DESTINATION = "share_destination_custom"
    const val PREFERENCE_DESTINATION = "share_destination_folder_uri"

    fun getDefaultDestinationDirectory(): File {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    }

    fun isCustomDestinationEnabled(context: Context): Boolean {
        return DefaultPreferences.get(context)
            .getBoolean(PREFERENCE_CUSTOMIZE_DESTINATION, false)
    }

    // Will return the appropriate directory, whether it is customized or not
    fun getDestinationDirectory(context: Context): DocumentFile {
        if (DefaultPreferences.get(context)
                .getBoolean(PREFERENCE_CUSTOMIZE_DESTINATION, false)
        ) {
            val path = DefaultPreferences.get(context)
                .getString(PREFERENCE_DESTINATION, null)
            if (path != null) {
                val treeDocumentFile = DocumentFile.fromTreeUri(context, path.toUri())
                if (treeDocumentFile != null && treeDocumentFile.canWrite()) { // Checks for FLAG_DIR_SUPPORTS_CREATE on directories
                    return treeDocumentFile
                } else {
                    // Maybe permission was revoked
                    Log.w("SharePlugin", "Share destination is not writable, falling back to default path.")
                }
            }
        }
        try {
            getDefaultDestinationDirectory().mkdirs()
        } catch (e: Exception) {
            Log.e("KDEConnect", "Exception", e)
        }
        return DocumentFile.fromFile(getDefaultDestinationDirectory())
    }

    fun saveStorageLocationPreference(context: Context, uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )

        val prefs = DefaultPreferences.get(context)
        prefs.edit { putString(PREFERENCE_DESTINATION, uri.toString()) }
        prefs.edit { putBoolean(PREFERENCE_CUSTOMIZE_DESTINATION, true) }
    }
}
