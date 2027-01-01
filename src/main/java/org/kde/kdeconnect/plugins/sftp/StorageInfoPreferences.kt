/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.core.device.protocol.ProtocolJson.json
import org.kde.kdeconnect_tp.R

/** Keeps the folders that the user shares with a device in the [preferences] of its plugin. */
class StorageInfoPreferences(context: Context, private val preferences: SharedPreferences) {

    val key: String = context.getString(R.string.sftp_preference_key_storage_info_list)

    fun read(): List<StorageInfo> {
        val stored = preferences.getString(key, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<SerializedStorageInfo>>(stored).map { it.toStorageInfo() }
        } catch (e: SerializationException) {
            // The user can choose the folders again
            Log.e(TAG, "Couldn't load storage info", e)
            emptyList()
        }
    }

    fun write(folders: List<StorageInfo>) {
        preferences.edit { putString(key, json.encodeToString(folders.map { it.toSerialized() })) }
    }

    private companion object {
        const val TAG = "StorageInfoPreferences"
    }
}
