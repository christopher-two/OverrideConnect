/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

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
