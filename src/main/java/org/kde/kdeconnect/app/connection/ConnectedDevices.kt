/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.observeDevicesAndPlugins
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin

fun DeviceRepository.getConnectedDevices(): List<ConnectedDevice> = connectedAmong(getDevices())

fun DeviceRepository.observeConnectedDevices(): Flow<List<ConnectedDevice>> =
    observeDevicesAndPlugins().map(::connectedAmong).distinctUntilChanged()

private fun connectedAmong(devices: List<Device>): List<ConnectedDevice> =
    devices.filter { it.isReachable && it.isPaired }.map { device ->
        ConnectedDevice(
            id = device.deviceId,
            name = device.name,
            hasCommands = device.getPlugin(RunCommandPlugin::class.java)?.commandList.orEmpty().isNotEmpty(),
        )
    }
