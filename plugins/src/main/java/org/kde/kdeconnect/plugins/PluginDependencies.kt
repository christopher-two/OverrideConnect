/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.plugins.clipboard.ClipboardListener
import org.kde.kdeconnect.plugins.inputdevicesreceiver.SharedCursor
import org.kde.kdeconnect.plugins.mpris.MprisMediaSession
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetRenderer
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetUpdater
import org.kde.kdeconnect.plugins.runcommand.WidgetDevicePreferences

/** What the services, receivers and activities of the plugins need, as Android creates them and gives them nothing. */
interface PluginDependencies {
    val appScreens: AppScreens
    val clipboardListener: ClipboardListener
    val deviceRepository: DeviceRepository
    val mediaSession: MprisMediaSession
    val sharedCursor: SharedCursor
    val widgetDevicePreferences: WidgetDevicePreferences
    val widgetRenderer: RunCommandWidgetRenderer
    val widgetUpdater: RunCommandWidgetUpdater
}
