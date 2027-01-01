/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.navigation

import android.content.Context
import android.content.Intent
import org.kde.kdeconnect.app.MainActivity
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.navigation.AppScreens
import org.kde.kdeconnect.feature.findmyphone.presentation.FindMyPhoneActivity

class AppScreensImpl(private val context: Context) : AppScreens {

    override fun app(): Intent = Intent(context, MainActivity::class.java)

    override fun devices(): Intent = app().putExtra(MainActivity.FLAG_FORCE_OVERVIEW, true)

    override fun device(deviceId: String?): Intent = app().putExtra(MainActivity.EXTRA_DEVICE_ID, deviceId)

    override fun tool(deviceId: String, screen: ToolScreen, playerName: String?): Intent = device(deviceId)
        // PendingIntents don't tell extras apart, but they do tell actions
        .setAction("org.kde.kdeconnect.OPEN_${screen.name}")
        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        .putExtra(MainActivity.EXTRA_TOOL, screen.name)
        .putExtra(MainActivity.EXTRA_PLAYER, playerName)

    override fun pluginSettings(deviceId: String, pluginKey: String): Intent = device(deviceId)
        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        .putExtra(MainActivity.EXTRA_PLUGIN_KEY, pluginKey)

    override fun ringing(deviceId: String): Intent = FindMyPhoneActivity.createIntent(context, deviceId)
}
