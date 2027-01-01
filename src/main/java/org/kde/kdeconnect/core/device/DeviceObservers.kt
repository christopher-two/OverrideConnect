/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.runningReduce

/** Emits the current status and then every change. */
fun Device.observeStatus(): Flow<DeviceStatus> = combine(nameFlow, isReachableFlow, ::DeviceStatus)

/** Emits once at the start, and again each time the plugins change, or what they know about the device. */
fun Device.observePluginChanges(): Flow<Unit> = callbackFlow {
    val listener = PluginsChangedListener { trySend(Unit) }
    addPluginsChangedListener(listener)
    trySend(Unit)
    awaitClose { removePluginsChangedListener(listener) }
}.conflate()

fun Device.observePairingEvents(): Flow<PairingEvent> = callbackFlow {
    val callback = object : PairingCallback {
        override fun incomingPairRequest() {
            trySend(PairingEvent.RequestedByPeer)
        }

        override fun pairingSuccessful() {
            trySend(PairingEvent.Paired)
        }

        override fun pairingFailed(error: String) {
            trySend(PairingEvent.Failed(error))
        }

        override fun unpaired(device: Device) {
            trySend(PairingEvent.Unpaired)
        }
    }
    addPairingCallback(callback)
    awaitClose { removePairingCallback(callback) }
}

/**
 * The device with that [deviceId], and then the one that takes its place each time that it's forgotten and found again.
 * While it's forgotten the last one stays, out of reach. Null only until there is one.
 */
fun DeviceRepository.observeDevice(deviceId: String): Flow<Device?> = observeDevices()
    .map { getDevice(deviceId) }
    .runningReduce { last, current -> current ?: last }
    // By identity, as the one that takes its place is equal to it
    .distinctUntilChanged { old, new -> old === new }

/** Like [DeviceRepository.observeDevices], but emits them again too when the plugins of any of them change. */
@OptIn(ExperimentalCoroutinesApi::class)
fun DeviceRepository.observeDevicesAndPlugins(): Flow<List<Device>> = observeDevices().flatMapLatest { devices ->
    (devices.map(Device::observePluginChanges) + flowOf(Unit)).merge().map { devices }
}
