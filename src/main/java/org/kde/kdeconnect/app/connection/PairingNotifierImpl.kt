/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import java.util.concurrent.ConcurrentHashMap
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.PairingNotifier
import org.kde.kdeconnect.core.common.notifications.NotificationChannelIds
import org.kde.kdeconnect.app.MainActivity
import org.kde.kdeconnect.feature.device.R as DeviceR
import org.kde.kdeconnect.plugins.R as PluginsR
import org.kde.kdeconnect_tp.R

/** A notification for each device, from which it can be accepted or rejected. */
class PairingNotifierImpl(private val context: Context) : PairingNotifier {

    private val notificationManager = context.getSystemService<NotificationManager>()
    private val notificationIds = ConcurrentHashMap<String, Int>() // By device id

    override fun show(device: Device) {
        hide(device.deviceId)
        val notificationId = SystemClock.elapsedRealtime().toInt()
        notificationIds[device.deviceId] = notificationId
        notificationManager?.notify(notificationId, createNotification(device))
    }

    override fun hide(deviceId: String) {
        notificationIds.remove(deviceId)?.let { notificationManager?.cancel(it) }
    }

    private fun createNotification(device: Device): Notification {
        val title = context.getString(R.string.pairing_request_from, device.name)
        val text = context.getString(R.string.pairing_verification_code, device.verificationKey)
        val open = createIntent(device.deviceId, OPEN_REQUEST, "PENDING", MainActivity.PAIRING_PENDING)
        val accept = createAnswerIntent(device.deviceId, ACCEPT_REQUEST, "ACCEPTED", MainActivity.PAIRING_ACCEPTED)
        val reject = createAnswerIntent(device.deviceId, REJECT_REQUEST, "REJECTED", MainActivity.PAIRING_REJECTED)
        return NotificationCompat.Builder(context, NotificationChannelIds.DEFAULT)
            .setContentTitle(title)
            .setContentText(text)
            .setTicker(context.getString(DeviceR.string.pair_requested))
            .setSmallIcon(PluginsR.drawable.ic_notification)
            .setContentIntent(open)
            .addAction(R.drawable.ic_accept_pairing_24dp, context.getString(DeviceR.string.pairing_accept), accept)
            .addAction(PluginsR.drawable.ic_reject_pairing_24dp, context.getString(DeviceR.string.pairing_reject), reject)
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_ALL)
            .build()
    }

    private fun createAnswerIntent(deviceId: String, requestCode: Int, action: String, status: String) =
        createIntent(deviceId, requestCode, action, status, PendingIntent.FLAG_ONE_SHOT)

    private fun createIntent(
        deviceId: String,
        requestCode: Int,
        action: String,
        status: String,
        flags: Int = 0,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            // PendingIntent matching ignores extras, so scope each action to this device.
            .setAction("org.kde.kdeconnect.PAIRING_$action.$deviceId")
            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(MainActivity.EXTRA_DEVICE_ID, deviceId)
            .putExtra(MainActivity.PAIR_REQUEST_STATUS, status)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE or flags,
        )
    }

    private companion object {
        const val OPEN_REQUEST = 1
        const val ACCEPT_REQUEST = 2
        const val REJECT_REQUEST = 4
    }
}
