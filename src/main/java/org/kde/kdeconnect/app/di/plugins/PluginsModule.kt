/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.plugins

import android.annotation.SuppressLint
import org.kde.kdeconnect.plugins.battery.BatteryPlugin
import org.kde.kdeconnect.plugins.clipboard.ClipboardListener
import org.kde.kdeconnect.plugins.clipboard.ClipboardPlugin
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityListener
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityReportPlugin
import org.kde.kdeconnect.plugins.contacts.ContactsPlugin
import org.kde.kdeconnect.plugins.digitizer.DigitizerPlugin
import org.kde.kdeconnect.plugins.findmyphone.FindMyPhonePlugin
import org.kde.kdeconnect.plugins.findremotedevice.FindRemoteDevicePlugin
import org.kde.kdeconnect.plugins.inputdevicesreceiver.InputDevicesReceiverPlugin
import org.kde.kdeconnect.plugins.inputdevicesreceiver.SharedCursor
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mousereceiver.MouseReceiverPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.mprisreceiver.MprisReceiverPlugin
import org.kde.kdeconnect.plugins.notifications.AppDatabase
import org.kde.kdeconnect.plugins.notifications.NotificationsPlugin
import org.kde.kdeconnect.plugins.ping.PingPlugin
import org.kde.kdeconnect.plugins.presenter.PresenterPlugin
import org.kde.kdeconnect.plugins.receivenotifications.ReceiveNotificationsPlugin
import org.kde.kdeconnect.plugins.remotekeyboard.RemoteKeyboardPlugin
import org.kde.kdeconnect.plugins.remotekeyboardime.RemoteKeyboardIMEPlugin
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin
import org.kde.kdeconnect.plugins.sftp.SftpPlugin
import org.kde.kdeconnect.plugins.sftp.SimpleSftpServer
import org.kde.kdeconnect.plugins.share.BackgroundActivityStarter
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.plugins.sms.SMSPlugin
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.telephony.TelephonyPlugin
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

/** The plugins, of which each device has its own, and what those without a feature share among the devices. */
@SuppressLint("NewApi") // All of them are created in any version, to read what they are. Only what they do needs a newer one
val pluginsModule = module {
    single { AppDatabase(androidContext()) }
    single { BackgroundActivityStarter(androidContext(), get()) }
    single { ClipboardListener(androidContext(), get()) }
    single { ConnectivityListener(androidContext()) }
    single { SharedCursor() }
    single { SimpleSftpServer(androidContext(), get()) }
    factoryOf(::BatteryPlugin)
    factory { ClipboardPlugin(inject()) }
    factoryOf(::ConnectivityReportPlugin)
    factoryOf(::ContactsPlugin)
    factoryOf(::DigitizerPlugin)
    factoryOf(::FindMyPhonePlugin)
    factoryOf(::FindRemoteDevicePlugin)
    factoryOf(::InputDevicesReceiverPlugin)
    factoryOf(::MousePadPlugin)
    factoryOf(::MouseReceiverPlugin)
    factoryOf(::MprisPlugin)
    factoryOf(::MprisReceiverPlugin)
    factoryOf(::NotificationsPlugin)
    factoryOf(::PingPlugin)
    factoryOf(::PresenterPlugin)
    factoryOf(::ReceiveNotificationsPlugin)
    factoryOf(::RemoteKeyboardIMEPlugin)
    factoryOf(::RemoteKeyboardPlugin)
    factoryOf(::RunCommandPlugin)
    factoryOf(::SMSPlugin)
    factoryOf(::SftpPlugin)
    factoryOf(::SharePlugin)
    factoryOf(::SystemVolumePlugin)
    factoryOf(::TelephonyPlugin)
}
