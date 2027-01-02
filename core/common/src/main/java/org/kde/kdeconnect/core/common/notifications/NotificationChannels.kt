/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.notifications

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import org.kde.kdeconnect.core.common.R

object NotificationChannels {
    fun initializeChannels(context: Context) {
        val persistentChannel = NotificationChannelCompat.Builder(NotificationChannelIds.PERSISTENT, NotificationManagerCompat.IMPORTANCE_MIN)
            .setName(context.getString(R.string.notification_channel_persistent))
            .build()
        val defaultChannel = NotificationChannelCompat.Builder(NotificationChannelIds.DEFAULT, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.notification_channel_default))
            .build()
        val mediaChannel = NotificationChannelCompat.Builder(NotificationChannelIds.MEDIA_CONTROL, NotificationManagerCompat.IMPORTANCE_LOW)
            .setName(context.getString(R.string.notification_channel_media_control))
            .build()
        val fileTransferDownloadChannel = NotificationChannelCompat.Builder(NotificationChannelIds.FILETRANSFER_DOWNLOAD, NotificationManagerCompat.IMPORTANCE_LOW)
            .setName(context.getString(R.string.notification_channel_filetransfer))
            .setVibrationEnabled(false)
            .build()
        val fileTransferDownloadCompleteChannel = NotificationChannelCompat.Builder(NotificationChannelIds.FILETRANSFER_COMPLETE, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_filetransfer_complete))
            .setVibrationEnabled(false)
            .build()
        val fileTransferUploadChannel = NotificationChannelCompat.Builder(NotificationChannelIds.FILETRANSFER_UPLOAD, NotificationManagerCompat.IMPORTANCE_LOW)
            .setName(context.getString(R.string.notification_channel_filetransfer_upload))
            .setVibrationEnabled(false)
            .build()
        val fileTransferErrorChannel = NotificationChannelCompat.Builder(NotificationChannelIds.FILETRANSFER_ERROR, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_filetransfer_error))
            .setVibrationEnabled(false)
            .build()
        val receiveNotificationChannel = NotificationChannelCompat.Builder(NotificationChannelIds.RECEIVENOTIFICATION, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.notification_channel_receivenotification))
            .build()
        val  highPriorityChannel= NotificationChannelCompat.Builder(NotificationChannelIds.HIGHPRIORITY, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_high_priority))
            .build()
        /* This notification should be highly visible *only* if the user looks at their phone */
        /* It should not be a distraction. It should be a convenient button to press          */
        val continueWatchingChannel = NotificationChannelCompat.Builder(NotificationChannelIds.CONTINUEWATCHING, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_keepwatching))
            .setVibrationEnabled(false)
            .setLightsEnabled(false)
            .setSound(null, null)
            .build()
        val channels = listOf(
            persistentChannel,
            defaultChannel, mediaChannel, fileTransferDownloadChannel, fileTransferDownloadCompleteChannel, fileTransferUploadChannel,
            fileTransferErrorChannel, receiveNotificationChannel, highPriorityChannel,
            continueWatchingChannel
        )

        val nm = NotificationManagerCompat.from(context)

        nm.createNotificationChannelsCompat(channels)

        // Delete any notification channels which weren't added.
        // Use this to deprecate old channels.
        nm.deleteUnlistedNotificationChannels(channels.map { channel -> channel.id })
    }

    /** For the notifications that go with the one of the service. */
    const val SERVICE_GROUP = "BackgroundService"

}
