/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

import androidx.lifecycle.SavedStateHandle
import io.mockk.every
import io.mockk.mockkClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.app.connection.ServiceNotificationFactory
import org.kde.kdeconnect.app.presentation.MainViewModel
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.DeviceConnections
import org.kde.kdeconnect.core.connection.DeviceLinks
import org.kde.kdeconnect.core.connection.NetworkAvailability
import org.kde.kdeconnect.core.connection.NetworkAvailabilityImpl
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.device.DeviceNameFetcher
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.DeviceRepositoryImpl
import org.kde.kdeconnect.core.device.PluginToolRunner
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.feature.about.presentation.about.AboutViewModel
import org.kde.kdeconnect.feature.about.presentation.licenses.LicensesViewModel
import org.kde.kdeconnect.feature.customdevices.presentation.CustomDevicesViewModel
import org.kde.kdeconnect.feature.device.presentation.DeviceViewModel
import org.kde.kdeconnect.feature.devicelist.presentation.DeviceListViewModel
import org.kde.kdeconnect.feature.findmyphone.presentation.FindMyPhoneViewModel
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogViewModel
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyStart
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyViewModel
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsViewModel
import org.kde.kdeconnect.feature.media.presentation.outputs.AudioOutputsViewModel
import org.kde.kdeconnect.feature.media.presentation.player.PlayerViewModel
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.NavigationStateSaver
import org.kde.kdeconnect.feature.pluginlist.presentation.PluginListViewModel
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository
import org.kde.kdeconnect.feature.pluginsettings.presentation.permission.PluginPermissionViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.PluginSettingsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsViewModel
import org.kde.kdeconnect.feature.presenter.presentation.PresenterViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.BigscreenViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.composetext.ComposeTextViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.DigitizerViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes.SendKeystrokesViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadViewModel
import org.kde.kdeconnect.feature.runcommand.presentation.commands.RunCommandViewModel
import org.kde.kdeconnect.feature.runcommand.presentation.link.CommandLinkViewModel
import org.kde.kdeconnect.feature.runcommand.presentation.widget.WidgetDeviceViewModel
import org.kde.kdeconnect.feature.settings.presentation.SettingsViewModel
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.presentation.ShareViewModel
import org.kde.kdeconnect.feature.share.presentation.sendfiles.SendFilesViewModel
import org.kde.kdeconnect.feature.trustednetworks.presentation.TrustedNetworksViewModel
import org.kde.kdeconnect.plugins.AppScreens
import org.kde.kdeconnect.plugins.clipboard.ClipboardListener
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityListener
import org.kde.kdeconnect.plugins.notifications.AppDatabase
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetUpdater
import org.kde.kdeconnect.plugins.sftp.SimpleSftpServer
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.scope.ActivityRetainedScopeArchetype
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication

/** A missing definition only fails when it's resolved, so what the app asks for is resolved here. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppModulesTest {

    @Before
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun resolvesWhatTheAppAsksFor() {
        val koin = koinApplication {
            androidContext(MockContext.create { every { getSystemService(any<Class<*>>()) } answers { mockkClass(firstArg<Class<Any>>().kotlin, relaxed = true) } })
            modules(appModules)
        }.koin
        assertNotNull(koin.get<NetworkTrustPolicy>())
        // The one that receives the links has to be the one that the screens observe
        assertSame(koin.get<DeviceRepositoryImpl>(), koin.get<DeviceRepository>())
        assertSame(koin.get<DeviceRepositoryImpl>(), koin.get<ConnectionReceiver>())
        assertNotNull(koin.get<RunCommandWidgetUpdater>())
        assertNotNull(koin.get<TrustedNetworksViewModel>())
        assertNotNull(koin.get<CustomDeviceHosts>())
        assertNotNull(koin.get<CustomDevicesViewModel> { parametersOf(SavedStateHandle()) })
        // The one that the service updates has to be the one that the screens follow
        assertSame(koin.get<NetworkAvailabilityImpl>(), koin.get<NetworkAvailability>())
        assertSame(koin.get<DeviceLinks>(), koin.get<DeviceLinks>())
        assertNotNull(koin.get<DeviceConnections>())
        assertNotNull(koin.get<ServiceNotificationFactory>())
        assertNotNull(koin.get<DeviceNameFetcher>())
        assertNotNull(koin.get<ClipboardListener>())
        assertNotNull(koin.get<SimpleSftpServer>())
        assertNotNull(koin.get<AppScreens>())
        assertNotNull(koin.get<FindMyPhoneViewModel> { parametersOf("a") })
        assertNotNull(koin.get<PluginToolRunner>())
        assertNotNull(koin.get<MainViewModel>())
        assertNotNull(koin.get<PluginPermissionViewModel>())
        // All the devices have the same listeners and the same choices about the notifications
        assertSame(koin.get<ConnectivityListener>(), koin.get<ConnectivityListener>())
        assertSame(koin.get<AppDatabase>(), koin.get<AppDatabase>())
        assertNotNull(koin.get<DeviceListViewModel>())
        assertNotNull(koin.get<DeviceViewModel> { parametersOf("a") })
        assertNotNull(koin.get<PluginListViewModel> { parametersOf("a") })
        assertNotNull(koin.get<PluginSettingsViewModel> { parametersOf("a", PluginKeys.MPRIS) })
        assertNotNull(koin.get<StorageLocationsViewModel> { parametersOf("a") })
        assertNotNull(koin.get<NotificationAppRepository>())
        assertNotNull(koin.get<RunCommandViewModel> { parametersOf("a") })
        assertNotNull(koin.get<CommandLinkViewModel> { parametersOf("a", "1") })
        assertNotNull(koin.get<WidgetDeviceViewModel> { parametersOf(1) })
        assertNotNull(koin.get<PresenterViewModel> { parametersOf("a") })
        assertNotNull(koin.get<TouchpadViewModel> { parametersOf("a") })
        assertNotNull(koin.get<ComposeTextViewModel> { parametersOf("a") })
        assertNotNull(koin.get<BigscreenViewModel> { parametersOf("a") })
        assertNotNull(koin.get<DigitizerViewModel> { parametersOf("a") })
        assertNotNull(koin.get<SendKeystrokesViewModel> { parametersOf("123") })
        assertNotNull(koin.get<ShareViewModel> { parametersOf(SharedContent.Text("x"), "a", SavedStateHandle()) })
        assertNotNull(koin.get<ShareViewModel> { parametersOf(SharedContent.Text("x"), null, SavedStateHandle()) })
        assertNotNull(koin.get<SendFilesViewModel> { parametersOf("a") })
        assertNotNull(koin.get<PlayerViewModel> { parametersOf("a", "vlc") })
        assertNotNull(koin.get<LyricsViewModel>())
        assertNotNull(koin.get<CatalogViewModel> { parametersOf("a") })
        assertNotNull(koin.get<IdentifyViewModel> { parametersOf(IdentifyStart("key")) })
        assertNotNull(koin.get<AudioOutputsViewModel> { parametersOf("a") })
        assertNotNull(koin.get<SettingsViewModel> { parametersOf(SavedStateHandle()) })
        assertNotNull(koin.get<AboutViewModel>())
        assertNotNull(koin.get<LicensesViewModel>())
    }

    @Test
    fun eachActivityHasItsOwnNavigation() {
        val koin = koinApplication { modules(appModules) }.koin
        val scope = koin.createScope("one", named("activity"), scopeArchetype = ActivityRetainedScopeArchetype)
        val otherScope = koin.createScope("other", named("activity"), scopeArchetype = ActivityRetainedScopeArchetype)

        // Moving with the controller has to move what the activity shows and saves
        scope.get<NavigationController>().showDevice("a")
        assertEquals("a", scope.get<MainNavigator>().state.value.selectedDeviceId)
        assertNull(otherScope.get<MainNavigator>().state.value.selectedDeviceId)
        otherScope.get<NavigationStateSaver>().restore(scope.get<NavigationStateSaver>().save())
        assertEquals("a", otherScope.get<MainNavigator>().state.value.selectedDeviceId)
    }
}
