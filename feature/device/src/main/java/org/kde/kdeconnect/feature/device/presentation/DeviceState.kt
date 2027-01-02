/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.EncryptionInfo
import org.kde.kdeconnect.feature.device.domain.model.PluginTool

data class DeviceState(
    /** Null until it's read. */
    val device: DeviceDetails? = null,
    /** Why the last try to pair failed, in the language of the user. */
    val pairingError: String? = null,
    val isRefreshing: Boolean = false,
    /** Null while the user isn't looking at it. */
    val encryptionInfo: EncryptionInfo? = null,
) {
    val isConnected: Boolean get() = device != null && device.isPaired && device.isReachable

    /** The media tool gives way to the card of what is playing. */
    val tools: List<PluginTool>
        get() = device?.tools.orEmpty().filterNot { device?.nowPlaying != null && it.pluginKey == PluginKeys.MPRIS }

    val canOpenPluginList: Boolean get() = device != null && (device.isPaired || device.isReachable)
    val canShowEncryption: Boolean get() = device?.isReachable == true
    val canCancelPairing: Boolean get() = device?.pairState == PairState.Requested
    val canUnpair: Boolean get() = device?.isPaired == true
    val hasMenu: Boolean get() = canOpenPluginList || canCancelPairing
}
