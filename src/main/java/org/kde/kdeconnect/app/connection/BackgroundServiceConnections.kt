/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import android.content.Context
import org.kde.kdeconnect.core.connection.DeviceConnections
import org.kde.kdeconnect.core.connection.DeviceLinks

/** Looking for devices needs the service, as Android may stop the app without it. */
class BackgroundServiceConnections(
    private val context: Context,
    private val deviceLinks: DeviceLinks,
) : DeviceConnections {

    override fun refresh() {
        if (deviceLinks.isStarted) {
            deviceLinks.refresh()
        } else {
            BackgroundService.startAndRefresh(context)
        }
    }
}
