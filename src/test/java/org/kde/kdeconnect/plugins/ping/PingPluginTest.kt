/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.ping

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Test
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.MockContext
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.navigation.AppScreens
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class PingPluginTest {

    @After
    fun cleanup() = stopKoin()

    // Mocks the necessary components to test the PingPlugin
    private fun executeWithMocks(test: (device: Device, plugin: PingPlugin, notificationManager: NotificationManager) -> Unit) {
        val plugin = PingPlugin()
        val notificationManager = mockk<NotificationManager> {
            every { notify(any(), any()) } returns Unit
        }
        val context = MockContext.create {
            every { getSystemService<NotificationManager>() } returns notificationManager
            every { getString(any()) } returns "STRING"
        }
        val device = mockk<Device> {
            every { name } returns "Test Device"
            every { sendPacket(any()) } returns Unit
        }
        val appScreens = mockk<AppScreens> {
            every { app() } answers { Intent() }
        }
        startKoin { modules(module { single { appScreens } }) }
        mockkStatic(PendingIntent::class) {
            every<PendingIntent> {
                PendingIntent.getActivity(any<Context>(), any(), any(), any())
            } returns mockk<PendingIntent>()
            mockkConstructor(Intent::class)
            every { anyConstructed<Intent>().setFlags(any()) } answers { self as Intent }
            mockkStatic(NotificationCompat.Builder::class) {
                mockkConstructor(NotificationCompat.Builder::class)
                every { anyConstructed<NotificationCompat.Builder>().build() } returns mockk()
                plugin.setContext(context, device)
                test(device, plugin, notificationManager)
            }
        }
    }

    @Test
    fun startPlugin() {
        executeWithMocks { device, plugin, notificationManager ->
            val entries = plugin.getUiMenuEntries()
            (entries.single().target as PluginToolTarget.Action).run()
            verify(exactly = 1) { device.sendPacket(match { np -> np.type == "kdeconnect.ping" && np.payload == null }) }
        }
    }

    // Tests all 3 return paths of PingPlugin.onPacketReceived

    @Test
    fun wrongPacketType() {
        executeWithMocks { device, plugin, notificationManager ->
            val np = NetworkPacket("kdeconnect.wrench")
            np["message"] = "Test Ping"
            assert(!plugin.onPacketReceived(np))
        }
    }

    @Test
    fun sendsNotificationNoMessage() {
        executeWithMocks { device, plugin, notificationManager ->
            val np = NetworkPacket("kdeconnect.ping")
            // np["message"] not set here
            assert(plugin.onPacketReceived(np))

            verify(exactly = 1) { notificationManager.notify(42, any()) }
        }
    }

    @Test
    fun sendsNotification() {
        executeWithMocks { device, plugin, notificationManager ->
            val np = NetworkPacket("kdeconnect.ping")
            np["message"] = "Test Ping"
            assert(plugin.onPacketReceived(np))

            verify(exactly = 1) { notificationManager.notify(not(42), any()) }
        }
    }
}
