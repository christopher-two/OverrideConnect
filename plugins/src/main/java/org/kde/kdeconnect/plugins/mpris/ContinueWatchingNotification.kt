/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import org.kde.kdeconnect.core.common.notifications.NotificationChannelIds
import org.kde.kdeconnect.core.designsystem.R as DesignSystemR
import org.kde.kdeconnect.core.device.LocalDeviceType
import org.kde.kdeconnect.plugins.R

/** Offers to go on in the phone with what has just stopped in the other device. */
class ContinueWatchingNotification(private val context: Context, private val deviceType: LocalDeviceType) {

    /** @param url the page where it was playing */
    fun show(title: String, url: String, position: Long) {
        val address = VideoAddress.toAddressAt(url, position, deviceType.isTv) ?: return
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(Intent.ACTION_VIEW, address.toUri()),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, NotificationChannelIds.CONTINUEWATCHING)
            .setContentTitle(context.getString(DesignSystemR.string.app_name))
            .setSmallIcon(R.drawable.ic_play_white)
            .setTimeoutAfter(VISIBLE_MS)
            .setContentIntent(openIntent)
            .setContentText(context.getString(R.string.mpris_keepwatching) + " " + title)
            .build()
        try {
            context.getSystemService<NotificationManager>()?.notify(NOTIFICATION_ID, notification)
        } catch (e: IllegalStateException) {
            Log.e("ContinueWatching", "Failed to post the notification", e)
        }
    }

    private companion object {
        const val NOTIFICATION_ID = 0xea94d2f7.toInt() // echo MprisContinueWatching | md5sum | head -c 8
        const val VISIBLE_MS = 3_000L
    }
}
