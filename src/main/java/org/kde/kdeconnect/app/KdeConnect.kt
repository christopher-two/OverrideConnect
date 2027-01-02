/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app

import android.app.Application
import android.os.Build
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.os.StrictMode.VmPolicy
import android.util.Log
import org.kde.kdeconnect.app.di.plugins.PluginDependenciesImpl
import org.kde.kdeconnect.app.di.appModules
import org.kde.kdeconnect.core.common.notifications.NotificationChannels
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.core.device.DeviceNameFetcher
import org.kde.kdeconnect.core.device.DeviceRepositoryImpl
import org.kde.kdeconnect.core.common.lifecycle.AppForeground
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.plugins.PluginDependencies
import org.kde.kdeconnect.plugins.PluginDependenciesOwner
import org.kde.kdeconnect.plugins.runcommand.CommandTitlePreference
import org.kde.kdeconnect_tp.BuildConfig
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.slf4j.impl.HandroidLoggerAdapter

/** Initializes everything that has to be ready when the app boots, before any other component runs. */
class KdeConnect : Application(), PluginDependenciesOwner {

    override val pluginDependencies: PluginDependencies = PluginDependenciesImpl()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KdeConnect)
            modules(appModules)
        }
        setupSL4JLogging()
        Log.d("KdeConnect/Application", "onCreate")
        get<DeviceCertificate>().initialize()
        NotificationChannels.initializeChannels(this)
        CommandTitlePreference.restoreTranslated(DefaultPreferences.get(this))
        get<AppForeground>().startObserving()
        get<DeviceRepositoryImpl>().loadRememberedDevices()
        get<DeviceNameFetcher>().fetchIfNeeded()

        if (BuildConfig.DEBUG && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vmPolicyBuilder = VmPolicy.Builder(StrictMode.getVmPolicy())
                .detectActivityLeaks()
                .detectLeakedClosableObjects()
                .detectLeakedRegistrationObjects()
                .detectFileUriExposure()
                .detectContentUriWithoutPermission()
                .detectCredentialProtectedWhileLocked()
                .detectIncorrectContextUse()
                .detectUnsafeIntentLaunch()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                vmPolicyBuilder.detectBlockedBackgroundActivityLaunch()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
                vmPolicyBuilder.detectImplicitUriPermissionGrant()
            }
            val threadPolicyBuilder = ThreadPolicy.Builder(StrictMode.getThreadPolicy())
                .detectUnbufferedIo()
                .detectResourceMismatches()
            StrictMode.setVmPolicy(vmPolicyBuilder.penaltyLog().build())
            StrictMode.setThreadPolicy(threadPolicyBuilder.penaltyLog().build())
        }
    }

    private fun setupSL4JLogging() {
        HandroidLoggerAdapter.DEBUG = BuildConfig.DEBUG
        HandroidLoggerAdapter.ANDROID_API_LEVEL = Build.VERSION.SDK_INT
        HandroidLoggerAdapter.APP_NAME = "KDEConnect"
    }

    override fun onTerminate() {
        Log.d("KdeConnect/Application", "onTerminate")
        super.onTerminate()
    }
}
