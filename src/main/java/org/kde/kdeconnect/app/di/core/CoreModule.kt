/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.core

import com.albertvaka.classindexksp.LoadablePlugin as loadablePlugins
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import kotlin.time.TimeSource
import org.kde.kdeconnect.core.common.sensors.Gyroscope
import org.kde.kdeconnect.core.common.sensors.GyroscopeImpl
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.lifecycle.AppForeground
import org.kde.kdeconnect.core.common.time.ElapsedRealtimeSource
import org.kde.kdeconnect.core.connection.DeviceLinks
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkAvailability
import org.kde.kdeconnect.core.connection.NetworkAvailabilityImpl
import org.kde.kdeconnect.core.connection.bluetooth.BluetoothLinkProvider
import org.kde.kdeconnect.core.connection.lan.LanLinkProvider
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.DeviceFactory
import org.kde.kdeconnect.core.device.DeviceFactoryImpl
import org.kde.kdeconnect.core.device.DeviceNameFetcher
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.DeviceRepositoryImpl
import org.kde.kdeconnect.core.device.DeviceStats
import org.kde.kdeconnect.core.device.DeviceStatsRepository
import org.kde.kdeconnect.core.device.DeviceStatsRepositoryImpl
import org.kde.kdeconnect.core.device.LastDeviceRepository
import org.kde.kdeconnect.core.device.LastDeviceRepositoryImpl
import org.kde.kdeconnect.core.device.LocalDevice
import org.kde.kdeconnect.core.device.LocalDeviceRepository
import org.kde.kdeconnect.core.device.LocalDeviceRepositoryImpl
import org.kde.kdeconnect.core.device.LocalDeviceType
import org.kde.kdeconnect.core.device.PluginToolRunner
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.device.usecase.AnswerPairingUseCase
import org.kde.kdeconnect.core.device.usecase.GetDeviceStatsUseCase
import org.kde.kdeconnect.core.device.usecase.GetLastDeviceUseCase
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.core.device.usecase.SetLastDeviceUseCase
import org.kde.kdeconnect.core.network.HttpClient
import org.kde.kdeconnect.core.network.HttpClientImpl
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.core.picture.RemotePictureLoaderImpl
import org.kde.kdeconnect.core.picture.SeedColorFinder
import org.kde.kdeconnect.core.picture.SeedColorFinderImpl
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.core.security.DeviceKeys
import org.kde.kdeconnect.core.security.LocalDeviceId
import org.kde.kdeconnect.core.security.TlsSockets
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.core.security.TrustedDevices
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

val coreModule = module {
    single { AppDispatchers() }
    single<TimeSource> { ElapsedRealtimeSource }
    single<Gyroscope> { GyroscopeImpl(androidContext()) }
    single { AppForeground() }

    single { LocalDeviceId(DefaultPreferences.get(androidContext())) }
    single { LocalDeviceType() }
    single { LocalDevice(DefaultPreferences.get(androidContext()), get(), get(), get(), get()) } bind LocalIdentity::class
    single { DeviceNameFetcher(get(), DefaultPreferences.get(androidContext()), get(), get()) }
    single<LocalDeviceRepository> { LocalDeviceRepositoryImpl(get(), DefaultPreferences.get(androidContext())) }

    single { DeviceKeys(DefaultPreferences.get(androidContext())) }
    single { DeviceCertificate(DefaultPreferences.get(androidContext()), get(), get(), get()) }
    single { TlsSockets(get(), get(), get()) }

    single { TrustedDevices(androidContext()) }
    single { PluginFactory(androidContext(), loadablePlugins) { get(it) } }
    single { DeviceStats() }
    single<DeviceStatsRepository> { DeviceStatsRepositoryImpl(get()) }
    single<LastDeviceRepository> { LastDeviceRepositoryImpl(androidContext()) }
    single<DeviceFactory> { DeviceFactoryImpl(androidContext(), get(), get(), get(), get(), get(), get()) }
    single { DeviceRepositoryImpl(get(), get(), get()) } binds
        arrayOf(DeviceRepository::class, ConnectionReceiver::class)

    single {
        val linkProviders = listOf(
            LanLinkProvider(androidContext(), get(), get(), get(), get(), get(), get()),
            BluetoothLinkProvider(androidContext(), get(), get(), get()),
        )
        DeviceLinks(linkProviders, get())
    }
    single { NetworkAvailabilityImpl() } bind NetworkAvailability::class

    single<HttpClientEngine> { OkHttp.create() }
    single<HttpClient> { HttpClientImpl(get(), get()) }
    single<RemotePictureLoader> { RemotePictureLoaderImpl(androidContext()) }
    single<SeedColorFinder> { SeedColorFinderImpl(get()) }

    factoryOf(::PluginToolRunner)

    factoryOf(::AnswerPairingUseCase)
    factoryOf(::GetDeviceStatsUseCase)
    factoryOf(::GetLastDeviceUseCase)
    factoryOf(::SetLastDeviceUseCase)
    factoryOf(::ObserveLocalDeviceNameUseCase)
    factoryOf(::RefreshConnectionsUseCase)
}
