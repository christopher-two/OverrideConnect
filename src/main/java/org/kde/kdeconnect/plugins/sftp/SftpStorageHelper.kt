/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.content.Context
import android.util.Log
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect_tp.R

object SftpStorageHelper {
    fun getStorageInfoList(context: Context, plugin: Plugin): MutableList<SftpPlugin.StorageInfo> {
        val deviceSettings = plugin.preferences
        val jsonString = deviceSettings.getString(
            context.getString(SftpPlugin.PREFERENCE_KEY_STORAGE_INFO_LIST),
            null
        ) ?: "[]"

        return try {
            SftpPlugin.StorageInfo.unserializeList(jsonString).toMutableList()
        } catch (e: SerializationException) {
            Log.e("SFTPSettings", "Couldn't load storage info", e)
            ArrayList()
        }
    }
}
