/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository

class FakeDeviceRepository(vararg devices: FakeDevice) : DeviceRepository {

    private val devices = MutableStateFlow(devices.toList())
    var reloadCount = 0
        private set

    fun setDevices(vararg devices: FakeDevice) {
        this.devices.value = devices.toList()
    }

    override fun getDevices(): List<Device> = devices.value.map { it.device }

    override fun getDevice(id: String?): Device? = getDevices().find { it.deviceId == id }

    override fun observeDevices(): Flow<List<Device>> = devices.map { list -> list.map { it.device } }

    override fun reloadAllPlugins() {
        reloadCount++
    }
}
