/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.runcommand

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.plugins.pluginDependencies

const val RUN_COMMAND_ACTION = "RUN_COMMAND_ACTION"
const val TARGET_COMMAND = "TARGET_COMMAND"
const val TARGET_DEVICE = "TARGET_DEVICE"

class RunCommandWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            context.pluginDependencies.widgetRenderer.render(appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            context.pluginDependencies.widgetDevicePreferences.remove(appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        context.pluginDependencies.widgetUpdater.start()
    }

    override fun onDisabled(context: Context) {
        context.pluginDependencies.widgetUpdater.stop()
        super.onDisabled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("WidgetProvider", "onReceive ${intent.action}")

        if (intent.action == RUN_COMMAND_ACTION) {
            val targetCommand = intent.getStringExtra(TARGET_COMMAND)
            val targetDevice = intent.getStringExtra(TARGET_DEVICE)
            val device = context.pluginDependencies.deviceRepository.getDevice(targetDevice)
            val plugin = device?.getPlugin<RunCommandPlugin>()
            // The plugin is kept while the device is unreachable, but we can't run commands then
            if (plugin != null && device.isReachable) {
                try {
                    plugin.runCommand(targetCommand)
                } catch (ex: Exception) {
                    Log.e("RunCommandWidget", "Error running command", ex)
                }
            } else {
                Log.w("RunCommandWidget", "Device not available or runcommand plugin disabled")
            }
        } else {
            super.onReceive(context, intent)
        }
    }
}
