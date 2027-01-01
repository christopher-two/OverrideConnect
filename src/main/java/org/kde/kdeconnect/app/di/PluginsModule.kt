/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

import org.kde.kdeconnect.plugins.clipboard.ClipboardListener
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityListener
import org.kde.kdeconnect.plugins.inputdevicesreceiver.SharedCursor
import org.kde.kdeconnect.plugins.notifications.AppDatabase
import org.kde.kdeconnect.plugins.sftp.SimpleSftpServer
import org.kde.kdeconnect.plugins.share.BackgroundActivityStarter
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** What the plugins without a feature share among the devices, as each device has its own plugins. */
val pluginsModule = module {
    single { AppDatabase(androidContext()) }
    single { BackgroundActivityStarter(androidContext(), get()) }
    single { ClipboardListener(androidContext(), get()) }
    single { ConnectivityListener(androidContext()) }
    single { SharedCursor() }
    single { SimpleSftpServer(androidContext(), get()) }
}
