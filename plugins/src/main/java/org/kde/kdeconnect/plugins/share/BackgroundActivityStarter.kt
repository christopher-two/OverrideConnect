/*
 * SPDX-FileCopyrightText: 2020 Vincent Blücher <vincent.bluecher@gmail.com>
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import org.kde.kdeconnect.core.common.lifecycle.AppForeground
import org.kde.kdeconnect.core.common.notifications.NotificationChannelIds
import org.kde.kdeconnect.plugins.R

/** Opens activities even when the app is not on screen. */
class BackgroundActivityStarter(private val context: Context, private val appForeground: AppForeground) {

    /**
     * On API 29+: post a high priority notification which starts the given Intent when clicked
     * On API <=28: launch a given Intent directly since no background restrictions apply on these platforms.
     * @param intent the Intent to be started
     * @param title a title which is shown in the notification on Android 10+
     */
    fun start(intent: Intent, title: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !appForeground.isInForeground) {
            val flags = PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, flags)
            val notification = NotificationCompat.Builder(context, NotificationChannelIds.HIGHPRIORITY)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true)
                .setContentTitle(title)
                .setContentText(context.getString(R.string.tap_to_open))
                .setSmallIcon(R.drawable.ic_notification)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            val id = SystemClock.elapsedRealtime().toInt()
            context.getSystemService<NotificationManager>()
                ?.notify(id, notification)
        } else {
            context.startActivity(intent)
        }
    }
}
