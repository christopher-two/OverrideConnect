/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.runcommand

import android.content.Intent
import android.widget.RemoteViewsService
import android.widget.RemoteViewsService.RemoteViewsFactory
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.plugins.pluginDependencies

class CommandsRemoteViewsService : RemoteViewsService() {
    private val deviceRepository: DeviceRepository by lazy { pluginDependencies.deviceRepository }
    private val widgetDevicePreferences: WidgetDevicePreferences by lazy { pluginDependencies.widgetDevicePreferences }

    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return RunCommandWidgetDataProvider(applicationContext, deviceRepository, widgetDevicePreferences, intent)
    }
}
