/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

import org.kde.kdeconnect.app.di.core.coreModule
import org.kde.kdeconnect.app.di.feature.aboutModule
import org.kde.kdeconnect.app.di.feature.customDevicesModule
import org.kde.kdeconnect.app.di.feature.deviceListModule
import org.kde.kdeconnect.app.di.feature.deviceModule
import org.kde.kdeconnect.app.di.feature.findMyPhoneModule
import org.kde.kdeconnect.app.di.feature.mediaModule
import org.kde.kdeconnect.app.di.feature.navigationModule
import org.kde.kdeconnect.app.di.feature.pluginListModule
import org.kde.kdeconnect.app.di.feature.pluginSettingsModule
import org.kde.kdeconnect.app.di.feature.presenterModule
import org.kde.kdeconnect.app.di.feature.remoteInputModule
import org.kde.kdeconnect.app.di.feature.runCommandModule
import org.kde.kdeconnect.app.di.feature.settingsModule
import org.kde.kdeconnect.app.di.feature.shareModule
import org.kde.kdeconnect.app.di.feature.trustedNetworksModule
import org.kde.kdeconnect.app.di.plugins.pluginsModule
import org.kde.kdeconnect.app.di.shell.shellModule
import org.koin.core.module.Module

/** Every module of the app. Each folder has those of one part of the project; this only puts them together. */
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
