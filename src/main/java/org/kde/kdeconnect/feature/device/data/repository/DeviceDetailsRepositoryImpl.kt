/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeDevice
import org.kde.kdeconnect.core.device.observePairingEvents
import org.kde.kdeconnect.core.device.observePluginChanges
import org.kde.kdeconnect.core.picture.SeedColorFinder
import org.kde.kdeconnect.core.security.CertificateReader
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.feature.device.data.mapper.toDetails
import org.kde.kdeconnect.plugins.mpris.observePlayers
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.EncryptionInfo
import org.kde.kdeconnect.feature.device.domain.model.NowPlaying
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository
import org.kde.kdeconnect.plugins.mpris.MprisPlugin

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceDetailsRepositoryImpl(
    private val deviceRepository: DeviceRepository,
    private val seedColorFinder: SeedColorFinder,
    private val deviceCertificate: DeviceCertificate,
) : DeviceDetailsRepository {

    override fun observeDevice(deviceId: String): Flow<DeviceDetails?> = deviceRepository.observeDevice(deviceId)
        .flatMapLatest { it?.observeDetails() ?: flowOf(null) }
        .distinctUntilChanged()
        .onEach { it?.nowPlaying?.findCoverColor() }

    private fun Device.observeDetails(): Flow<DeviceDetails> = combine(
        nameFlow,
        isReachableFlow,
        pairStatusFlow,
        observePluginChanges(),
        observeMedia(),
    ) { _, _, _, _, _ -> toDetails() }

    override fun observePairingEvents(deviceId: String): Flow<PairingEvent> =
        deviceRepository.observeDevice(deviceId).flatMapLatest { it?.observePairingEvents() ?: emptyFlow() }

    override fun getEncryptionInfo(deviceId: String): EncryptionInfo? =
        deviceRepository.getDevice(deviceId)?.let { device ->
            EncryptionInfo(
                localFingerprint = CertificateReader.getFingerprint(deviceCertificate.certificate),
                remoteFingerprint = CertificateReader.getFingerprint(device.certificate),
                protocolVersion = device.protocolVersion,
            )
        }

    /** Now, so that the player has it from the first frame when it opens. */
    private suspend fun NowPlaying.findCoverColor() {
        cover?.let { seedColorFinder.find(coverUrl, it) }
    }

    private fun Device.observeMedia(): Flow<Unit> = observePluginChanges()
        .map { getPlugin<MprisPlugin>() }
        .distinctUntilChanged()
        .flatMapLatest { it?.observePlayers() ?: flowOf(Unit) }
}
