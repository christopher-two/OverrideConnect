/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.plugins

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.plugins.AppScreens
import org.kde.kdeconnect.plugins.PluginDependencies
import org.kde.kdeconnect.plugins.clipboard.ClipboardListener
import org.kde.kdeconnect.plugins.inputdevicesreceiver.SharedCursor
import org.kde.kdeconnect.plugins.mpris.MprisMediaSession
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetRenderer
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetUpdater
import org.kde.kdeconnect.plugins.runcommand.WidgetDevicePreferences
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal class PluginDependenciesImpl : PluginDependencies, KoinComponent {
    override val appScreens: AppScreens by inject()
    override val clipboardListener: ClipboardListener by inject()
    override val deviceRepository: DeviceRepository by inject()
    override val mediaSession: MprisMediaSession by inject()
    override val sharedCursor: SharedCursor by inject()
    override val widgetDevicePreferences: WidgetDevicePreferences by inject()
    override val widgetRenderer: RunCommandWidgetRenderer by inject()
    override val widgetUpdater: RunCommandWidgetUpdater by inject()
}
