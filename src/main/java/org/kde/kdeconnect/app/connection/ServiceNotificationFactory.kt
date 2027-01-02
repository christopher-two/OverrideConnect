/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import org.kde.kdeconnect.app.entry.SendFilesActivity
import org.kde.kdeconnect.core.common.notifications.NotificationChannels
import org.kde.kdeconnect.core.designsystem.R as DesignSystemR
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.common.notifications.NotificationChannelIds
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.plugins.AppScreens
import org.kde.kdeconnect.plugins.R as PluginsR
import org.kde.kdeconnect.plugins.clipboard.ClipboardFloatingActivity
import org.kde.kdeconnect.plugins.clipboard.ClipboardPlugin
import org.kde.kdeconnect.app.MainActivity
import org.kde.kdeconnect_tp.R

/**
 * Creates the notification that the service has to show to keep running.
 * See https://developer.android.com/guide/components/services#Foreground
 */
class ServiceNotificationFactory(
    private val context: Context,
    private val appScreens: AppScreens,
) {

    fun create(devices: List<ConnectedDevice>): Notification {
        val notification = createBase(openAppIntent(devices.singleOrNull()))
        if (devices.isEmpty()) {
            return notification
                .setContentText(context.getString(R.string.foreground_notification_no_devices))
                .build()
        }
        val names = devices.joinToString(", ") { it.name }
        notification.setContentText(context.getString(R.string.foreground_notification_devices, names))

        // Adding an action button to send clipboard manually in Android 10 and later.
        if (!ClipboardPlugin.canSyncAutomatically(context)) {
            notification.addAction(R.string.foreground_notification_send_clipboard, sendClipboardIntent())
        }
        // With more than one there is no telling for which one they would be
        devices.singleOrNull()?.let { device ->
            notification.addAction(UiR.string.send_files, sendFilesIntent(device.id))
            if (device.hasCommands) {
                val intent = appScreens.tool(device.id, ToolScreen.RunCommand)
                notification.addAction(UiR.string.pref_plugin_runcommand, intent)
            }
        }
        return notification.build()
    }

    private fun createBase(contentIntent: Intent) =
        NotificationCompat.Builder(context, NotificationChannelIds.PERSISTENT).apply {
            setSmallIcon(PluginsR.drawable.ic_notification)
            setOngoing(true)
            setContentIntent(contentIntent.toPendingIntent())
            // MIN so it's not shown in the status bar before Oreo, on Oreo it will be bumped to LOW
            setPriority(NotificationCompat.PRIORITY_MIN)
            setShowWhen(false)
            setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            setAutoCancel(false)
            setGroup(NotificationChannels.SERVICE_GROUP)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                // Pre-oreo, the notification will have an empty title line without this
                setContentTitle(context.getString(DesignSystemR.string.app_name))
            }
        }

    private fun openAppIntent(onlyDevice: ConnectedDevice?) = appScreens.app().apply {
        // PendingIntent matching ignores extras, so add an action to avoid other notifications that also
        // open MainActivity replacing the device id extra below.
        action = "org.kde.kdeconnect.FOREGROUND_NOTIFICATION"
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        if (onlyDevice != null) {
            putExtra(MainActivity.EXTRA_DEVICE_ID, onlyDevice.id)
        }
    }

    private fun sendClipboardIntent(): Intent = ClipboardFloatingActivity.getIntent(context, true)
        .setAction("org.kde.kdeconnect.FOREGROUND_NOTIFICATION_SEND_CLIPBOARD")

    private fun sendFilesIntent(deviceId: String): Intent = SendFilesActivity.createIntent(context, deviceId)
        .setAction("org.kde.kdeconnect.FOREGROUND_NOTIFICATION_SEND_FILE")

    private fun NotificationCompat.Builder.addAction(title: Int, intent: Intent) =
        addAction(0, context.getString(title), intent.toPendingIntent())

    private fun Intent.toPendingIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        this,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
