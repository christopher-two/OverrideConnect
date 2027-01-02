/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.notifications

import android.content.Context
import android.os.Build
import androidx.core.content.edit
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

/** Whether the user wants the notification of the service. Android shows it anyway since 8. */
object PersistentNotification {
    const val KEY_PERSISTENT_NOTIFICATION = "persistentNotification"

    fun setPersistentNotificationEnabled(context: Context, enabled: Boolean) {
        val prefs = DefaultPreferences.get(context)
        prefs.edit { putBoolean(KEY_PERSISTENT_NOTIFICATION, enabled) }
    }

    fun isPersistentNotificationEnabled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return true
        }
        val prefs = DefaultPreferences.get(context)
        return prefs.getBoolean(KEY_PERSISTENT_NOTIFICATION, false)
    }
}
