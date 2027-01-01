/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/** Which device each of the placed widgets shows the commands of. */
class WidgetDevicePreferences(private val context: Context) {

    private val preferences: SharedPreferences
        get() = context.getSharedPreferences("org.kde.kdeconnect_tp.WidgetProvider", Context.MODE_PRIVATE)

    fun getDeviceId(widgetId: Int): String? = preferences.getString(keyOf(widgetId), null)

    fun setDeviceId(widgetId: Int, deviceId: String) = preferences.edit { putString(keyOf(widgetId), deviceId) }

    fun remove(widgetId: Int) = preferences.edit { remove(keyOf(widgetId)) }

    private fun keyOf(widgetId: Int) = "appwidget_$widgetId"
}
