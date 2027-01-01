/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.notifications

import android.service.notification.StatusBarNotification

interface NotificationListener {
    fun onNotificationPosted(statusBarNotification: StatusBarNotification)
    fun onNotificationRemoved(statusBarNotification: StatusBarNotification)
    fun onListenerConnected(service: NotificationReceiver)
}
