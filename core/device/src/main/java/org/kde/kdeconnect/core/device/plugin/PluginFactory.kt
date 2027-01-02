/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.plugin

import android.content.Context
import android.util.Log
import kotlin.reflect.KClass
import org.kde.kdeconnect.core.device.Device

/**
 * Knows every plugin of the app, and makes those of each device.
 *
 * @param pluginClasses those marked with [LoadablePlugin]
 * @param create gives a new plugin with what it needs
 */
class PluginFactory(
    private val context: Context,
    private val pluginClasses: Set<KClass<out Plugin>>,
    private val create: (KClass<out Plugin>) -> Plugin,
) {

    private val pluginInfo: Map<String, PluginInfo> by lazy(::findPlugins)

    private fun findPlugins(): Map<String, PluginInfo> = pluginClasses
        .map(create)
        .onEach { it.setContext(context, null) }
        .associate { it.pluginKey to PluginInfo(it) }
        .also { Log.i("PluginFactory", "Loaded ${it.size} plugins") }

    val availablePlugins: Set<String>
        get() = pluginInfo.keys
    val incomingCapabilities: Set<String>
        get() = pluginInfo.values.flatMap { plugin -> plugin.supportedPacketTypes }.toSet()
    val outgoingCapabilities: Set<String>
        get() = pluginInfo.values.flatMap { plugin -> plugin.outgoingPacketTypes }.toSet()

    fun getPluginInfo(pluginKey: String): PluginInfo = pluginInfo[pluginKey]!!

    fun sortPluginList(plugins: Collection<String>): List<String> {
        return plugins.sortedBy { pluginInfo[it]?.displayName }
    }

    fun instantiatePluginForDevice(pluginKey: String, device: Device): Plugin? {
        try {
            val plugin = pluginInfo[pluginKey]?.pluginClass?.let(create)?.apply { setContext(context, device) }
            return plugin
        } catch (e: Exception) {
            Log.e("PluginFactory", "Could not instantiate plugin: $pluginKey", e)
            return null
        }
    }

    fun pluginsForCapabilities(incoming: Set<String>, outgoing: Set<String>): Set<String> {
        if (incoming.isEmpty() || outgoing.isEmpty()) {
            return availablePlugins // Assume all are supported
        }

        fun hasCommonCapabilities(info: PluginInfo): Boolean =
            outgoing.any { it in info.supportedPacketTypes } ||
            incoming.any { it in info.outgoingPacketTypes }

        val (used, unused) = pluginInfo.entries.partition { hasCommonCapabilities(it.value) }

        for (pluginId in unused.map { it.key }) {
            Log.d("PluginFactory", "Won't load $pluginId because of unmatched capabilities")
        }

        return used.map { it.key }.toSet()
    }
}
