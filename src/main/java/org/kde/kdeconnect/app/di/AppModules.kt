/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

import org.kde.kdeconnect.core.di.coreModule
import org.kde.kdeconnect.feature.about.di.aboutModule
import org.kde.kdeconnect.feature.customdevices.di.customDevicesModule
import org.kde.kdeconnect.feature.device.di.deviceModule
import org.kde.kdeconnect.feature.devicelist.di.deviceListModule
import org.kde.kdeconnect.feature.findmyphone.di.findMyPhoneModule
import org.kde.kdeconnect.feature.media.di.mediaModule
import org.kde.kdeconnect.feature.navigation.di.navigationModule
import org.kde.kdeconnect.feature.pluginlist.di.pluginListModule
import org.kde.kdeconnect.feature.pluginsettings.di.pluginSettingsModule
import org.kde.kdeconnect.feature.presenter.di.presenterModule
import org.kde.kdeconnect.feature.remoteinput.di.remoteInputModule
import org.kde.kdeconnect.feature.runcommand.di.runCommandModule
import org.kde.kdeconnect.feature.settings.di.settingsModule
import org.kde.kdeconnect.feature.share.di.shareModule
import org.kde.kdeconnect.feature.trustednetworks.di.trustedNetworksModule
import org.koin.core.module.Module

/** Every module of the app. Each feature declares its own; this only puts them together. */
val appModules: List<Module> = listOf(
    aboutModule,
    coreModule,
    customDevicesModule,
    deviceListModule,
    deviceModule,
    findMyPhoneModule,
    mediaModule,
    navigationModule,
    pluginListModule,
    pluginSettingsModule,
    pluginsModule,
    presenterModule,
    remoteInputModule,
    runCommandModule,
    settingsModule,
    shareModule,
    shellModule,
    trustedNetworksModule,
)
