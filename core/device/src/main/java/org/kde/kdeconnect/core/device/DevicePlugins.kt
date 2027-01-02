/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.Context
import android.util.Log
import androidx.annotation.WorkerThread
import androidx.core.content.edit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.concurrent.CopyOnWriteArrayList
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.TrustedDevices

/** The plugins of [device]: which ones it has, and which of them can work right now. */
internal class DevicePlugins(
    private val device: Device,
    supported: Set<String>,
    private val pluginFactory: PluginFactory,
    private val trustedDevices: TrustedDevices,
) {

    /**
     * Plugins that have matching capabilities.
     */
    var supported: Set<String> = supported
        private set

    /**
     * Plugins that have been instantiated successfully. A subset of [supported].
     */
    val loaded: ConcurrentMap<String, Plugin> = ConcurrentHashMap()

    /**
     * Plugins that have not been instantiated because of missing permissions.
     * The [supported] ones that aren't in [loaded] will be here.
     */
    val withoutPermissions: ConcurrentMap<String, Plugin> = ConcurrentHashMap()

    /**
     * Subset of [loaded] that, despite being able to run, will have some limitation because of missing permissions.
     */
    val withoutOptionalPermissions: ConcurrentMap<String, Plugin> = ConcurrentHashMap()

    /**
     * Same as [loaded] but indexed by incoming packet type
     */
    private var keysByPacketType: Map<String, List<String>> = emptyMap()

    private val changeListeners = CopyOnWriteArrayList<PluginsChangedListener>()

    fun addChangeListener(listener: PluginsChangedListener) = changeListeners.add(listener)

    fun removeChangeListener(listener: PluginsChangedListener) = changeListeners.remove(listener)

    fun notifyChanged() = changeListeners.forEach { it.onPluginsChanged(device) }

    fun updateCapabilities(incoming: Set<String>, outgoing: Set<String>) {
        supported = pluginFactory.pluginsForCapabilities(incoming, outgoing)
    }

    fun setEnabled(pluginKey: String, isEnabled: Boolean) {
        trustedDevices.getSettings(device.deviceId).edit { putBoolean(pluginKey, isEnabled) }
        reload()
    }

    fun isEnabled(pluginKey: String): Boolean {
        val enabledByDefault = pluginFactory.getPluginInfo(pluginKey).isEnabledByDefault
        return trustedDevices.getSettings(device.deviceId).getBoolean(pluginKey, enabledByDefault)
    }

    @WorkerThread
    fun onPacketReceived(np: NetworkPacket) {
        val targetKeys = keysByPacketType[np.type].orEmpty()
        if (targetKeys.isEmpty()) {
            Log.w(TAG, "Ignoring packet with type ${np.type} because no plugin can handle it")

            // If there is a payload close it to not leak sockets
            np.payload?.close()
            return
        }
        targetKeys.mapNotNull { loaded[it] }.forEach { deliver(np, it) }
    }

    private fun deliver(np: NetworkPacket, plugin: Plugin) {
        try {
            if (device.isPaired) {
                plugin.onPacketReceived(np)
            } else {
                plugin.onUnpairedDevicePacketReceived(np)
            }
        } catch (e: Exception) {
            // A plugin that fails can't take the connection, or the other plugins, with it
            Log.e(TAG, "Exception in ${plugin.pluginKey}'s onPacketReceived()", e)
        }
    }

    fun notifyUnpaired(context: Context, deviceId: String) {
        for (pluginKey in supported) {
            // This is a hacky way to temporarily create plugins just so that they can be notified of the
            // device being unpaired. This else part will only come into picture when 1) the user tries to
            // unpair a device while that device is not reachable or 2) the plugin was never initialized
            // for this device, e.g., the plugins that need additional permissions from the user, and those
            // permissions were never granted.
            val plugin = loaded[pluginKey] ?: pluginFactory.instantiatePluginForDevice(pluginKey, device)
            plugin?.onDeviceUnpaired(context, deviceId)
        }
    }

    @Synchronized
    @WorkerThread
    fun reload() {
        Log.i(TAG, "${device.name}: reloading plugins")
        val isReachable = device.isReachable
        val newKeysByPacketType = mutableMapOf<String, MutableList<String>>()

        val existingPluginKeys = loaded.keys + withoutPermissions.keys + withoutOptionalPermissions.keys
        (existingPluginKeys - supported).forEach(::remove)

        supported.forEach { pluginKey ->
            val pluginInfo = pluginFactory.getPluginInfo(pluginKey)
            val canLoad = if (device.isPaired) {
                // Kept-alive plugins aren't instantiated while unreachable, only kept if they already were
                isReachable || (pluginInfo.keepAliveWhenUnreachable && loaded.containsKey(pluginKey))
            } else {
                isReachable && pluginInfo.listenToUnpaired
            }
            val pluginEnabled = canLoad && isEnabled(pluginKey)

            if (!pluginEnabled) {
                remove(pluginKey)
            } else if (isReachable) {
                if (add(pluginKey)) {
                    pluginInfo.supportedPacketTypes.forEach { packetType ->
                        newKeysByPacketType.getOrPut(packetType) { mutableListOf() }.add(pluginKey)
                    }
                }
            } else {
                // Kept alive, but destroyed until the device is reachable again
                loaded[pluginKey]?.let { destroy(pluginKey, it) }
            }
        }

        keysByPacketType = newKeysByPacketType

        notifyChanged()
    }

    // Helper function for reload(), do not call from elsewhere
    // Places the plugin in one of these buckets:
    // - required permissions missing: withoutPermissions only
    // - required permissions missing, loadPluginWhenRequiredPermissionsMissing() == true: loadedPlugins + withoutPermissions
    // - optional permissions missing: loadedPlugins + withoutOptionalPermissions
    // - all permissions granted: loadedPlugins only
    // returns true if the plugin ended up in loadedPlugins
    private fun add(pluginKey: String): Boolean {
        val plugin = loaded[pluginKey]
            ?: pluginFactory.instantiatePluginForDevice(pluginKey, device)
                ?: return false

        if (!plugin.isCompatible) {
            Log.d(TAG, "Minimum requirements (e.g. API level) not fulfilled $pluginKey")
            return false
        }

        if (!plugin.checkRequiredPermissions()) {
            Log.d(TAG, "No permission $pluginKey")
            withoutPermissions[pluginKey] = plugin
            withoutOptionalPermissions.remove(pluginKey)
            if (plugin.loadPluginWhenRequiredPermissionsMissing()) {
                loaded[pluginKey] = plugin
            } else {
                loaded.remove(pluginKey)
                destroy(pluginKey, plugin) // In case it was loaded before losing the permission
                return false
            }
        } else {
            Log.d(TAG, "Permissions OK $pluginKey")
            loaded[pluginKey] = plugin
            withoutPermissions.remove(pluginKey)
            if (plugin.checkOptionalPermissions()) {
                Log.d(TAG, "Optional Permissions OK $pluginKey")
                withoutOptionalPermissions.remove(pluginKey)
            } else {
                Log.d(TAG, "No optional permission $pluginKey")
                withoutOptionalPermissions[pluginKey] = plugin
            }
        }

        try {
            plugin.create()
        } catch (e : Exception) {
            Log.e(TAG, "plugin failed to load $pluginKey", e)
            remove(pluginKey)
            return false
        }
        return true
    }

    // Helper function for reload(), do not call from elsewhere
    private fun remove(pluginKey: String): Boolean {
        val plugin = loaded.remove(pluginKey)
        withoutPermissions.remove(pluginKey)
        withoutOptionalPermissions.remove(pluginKey)
        if (plugin == null) return false

        destroy(pluginKey, plugin)
        return true
    }

    private fun destroy(pluginKey: String, plugin: Plugin) {
        try {
            plugin.destroy()
        } catch (e: Exception) {
            Log.e(TAG, "Exception calling onDestroy for plugin $pluginKey", e)
        }
    }

    private companion object {
        const val TAG = "KDE/DevicePlugins"
    }
}
