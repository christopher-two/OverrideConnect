/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.core.device.plugin.Plugin

/** The devices the app knows about: the paired ones, plus those that are reachable right now. */
interface DeviceRepository {

    fun getDevices(): List<Device>

    fun getDevice(deviceId: String?): Device?

    /**
     * The current devices, and again each time one is added, removed, renamed, paired, unpaired,
     * connected or disconnected. A [Device] is mutable, so the same instances can come more than once.
     * Changes that come faster than they are collected are merged into one.
     */
    fun observeDevices(): Flow<List<Device>>

    /** To be called when the user grants a permission that plugins may be waiting for. */
    fun reloadAllPlugins()
}

inline fun <reified T : Plugin> DeviceRepository.getPlugin(deviceId: String?): T? =
    getDevice(deviceId)?.getPlugin(T::class.java)
