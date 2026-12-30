/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.compose.screen.pluginsettings.PluginSettingsRoute

class PluginSettingsActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsDeviceId = intent.getStringExtra(EXTRA_DEVICE_ID)
            ?: throw RuntimeException("You must start DeviceSettingActivity using an intent that has a $EXTRA_DEVICE_ID extra")

        // Don't restore a specific plugin settings screen if the plugin is no longer available
        val savedOpenPluginKey = savedInstanceState?.getString(STATE_OPEN_PLUGIN_KEY)
        val canRestore = savedOpenPluginKey == null ||
            KdeConnect.getInstance().getDevice(settingsDeviceId)
                ?.getPluginIncludingWithoutPermissions(savedOpenPluginKey) != null
        val initialPluginKey = if (canRestore) intent.getStringExtra(EXTRA_PLUGIN_KEY) else null

        setComposeContent {
            PluginSettingsRoute(
                deviceId = settingsDeviceId,
                initialPluginKey = initialPluginKey,
                onFinish = { finish() },
            )
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID: String = "deviceId"
        const val EXTRA_PLUGIN_KEY: String = "pluginKey"
        private const val STATE_OPEN_PLUGIN_KEY = "openPluginKey"

        fun createIntent(context: Context, deviceId: String, pluginKey: String? = null): Intent =
            Intent(context, PluginSettingsActivity::class.java).apply {
                putExtra(EXTRA_DEVICE_ID, deviceId)
                pluginKey?.let { putExtra(EXTRA_PLUGIN_KEY, it) }
            }
    }
}
