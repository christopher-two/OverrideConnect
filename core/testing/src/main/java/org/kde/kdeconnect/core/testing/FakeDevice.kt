/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import io.mockk.every
import io.mockk.mockk
import java.security.cert.X509Certificate
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.device.PairingCallback
import org.kde.kdeconnect.core.device.PluginsChangedListener
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.protocol.DeviceType

/** A [Device] whose state the test sets by hand, and that keeps the callbacks it's given. */
class FakeDevice(
    id: String,
    isPaired: Boolean = false,
    notBefore: Date = Date(System.currentTimeMillis() - 1.days.inWholeMilliseconds),
    notAfter: Date = Date(System.currentTimeMillis() + 1.days.inWholeMilliseconds),
) {
    val links = mutableListOf<BaseLink>()
    val pairingCallbacks = mutableListOf<PairingCallback>()
    val pluginsChangedListeners = mutableListOf<PluginsChangedListener>()

    val name = MutableStateFlow(id)
    val isConnected = MutableStateFlow(false)
    val pairState = MutableStateFlow(if (isPaired) PairState.Paired else PairState.NotPaired)
    var isPaired: Boolean
        get() = pairState.value == PairState.Paired
        set(value) {
            pairState.value = if (value) PairState.Paired else PairState.NotPaired
        }

    private val plugins = ConcurrentHashMap<String, Plugin>()

    private val x509Certificate = mockk<X509Certificate>().also {
        every { it.notBefore } returns notBefore
        every { it.notAfter } returns notAfter
    }

    val device = mockk<Device>(relaxed = true).also {
        every { it.deviceId } returns id
        // As the real one: the same device found again is equal to the one that was forgotten
        every { it == any() } answers { (firstArg<Any?>() as? Device)?.deviceId == id }
        every { it.hashCode() } returns id.hashCode()
        every { it.name } answers { name.value }
        every { it.nameFlow } returns name
        every { it.deviceType } returns DeviceType.LAPTOP
        every { it.isPaired } answers { this@FakeDevice.isPaired }
        every { it.pairStatus } answers { pairState.value }
        every { it.pairStatusFlow } returns pairState
        every { it.isReachable } answers { links.isNotEmpty() || isConnected.value }
        every { it.isReachableFlow } returns isConnected
        every { it.certificate } returns x509Certificate
        every { it.addLink(any()) } answers { links.add(firstArg()) }
        every { it.removeLink(any()) } answers { links.remove(firstArg<BaseLink>()) }
        every { it.addPairingCallback(any()) } answers { pairingCallbacks.add(firstArg()) }
        every { it.removePairingCallback(any()) } answers { pairingCallbacks.remove(firstArg<PairingCallback>()) }
        every { it.addPluginsChangedListener(any()) } answers { pluginsChangedListeners.add(firstArg()) }
        every { it.removePluginsChangedListener(any()) } answers {
            pluginsChangedListeners.remove(firstArg<PluginsChangedListener>())
        }
        every { it.loadedPlugins } returns plugins
        every { it.pluginsWithoutPermissions } returns ConcurrentHashMap()
        every { it.pluginsWithoutOptionalPermissions } returns ConcurrentHashMap()
        every { it.getPlugin(any<Class<Plugin>>()) } answers {
            plugins.values.find { plugin -> firstArg<Class<Plugin>>().isInstance(plugin) }
        }
    }

    fun setPlugins(vararg newPlugins: Plugin) {
        plugins.clear()
        newPlugins.associateByTo(plugins) { it.pluginKey }
        notifyPluginsChanged()
    }

    fun notifyPluginsChanged() = pluginsChangedListeners.toList().forEach { it.onPluginsChanged(device) }
}
