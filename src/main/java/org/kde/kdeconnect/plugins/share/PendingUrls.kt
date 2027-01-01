/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

/** The links that were shared with a device while it was away, to be delivered when it's back. */
class PendingUrls(private val context: Context) {

    private val preferences: SharedPreferences
        get() = DefaultPreferences.get(context)

    fun add(deviceId: String, urls: Collection<String>) {
        val pending = preferences.getStringSet(keyOf(deviceId), null).orEmpty()
        preferences.edit { putStringSet(keyOf(deviceId), pending + urls) }
    }

    /** Returns them and forgets them. */
    fun take(deviceId: String): List<String> {
        val pending = preferences.getStringSet(keyOf(deviceId), null).orEmpty().toList()
        if (pending.isNotEmpty()) remove(deviceId)
        return pending
    }

    fun remove(deviceId: String) = preferences.edit { remove(keyOf(deviceId)) }

    private fun keyOf(deviceId: String) = "key_unreachable_url_list$deviceId"
}
