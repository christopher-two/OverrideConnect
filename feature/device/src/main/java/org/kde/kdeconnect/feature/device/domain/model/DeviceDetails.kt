/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.model

import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.protocol.DeviceType

/** What is known of a device. What its plugins tell is only there while it's paired and within reach. */
data class DeviceDetails(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isReachable: Boolean,
    val pairState: PairState,
    /** What both devices show while they pair, for the user to compare. */
    val verificationKey: String? = null,
    val battery: Battery? = null,
    /** The kinds of network it's on, like "5G". */
    val networkTypes: List<String> = emptyList(),
    val nowPlaying: NowPlaying? = null,
    val tools: List<PluginTool> = emptyList(),
    /** What is done without leaving the screen, like making the device ring. */
    val quickActions: List<PluginTool> = emptyList(),
    val restrictedPlugins: List<RestrictedPlugin> = emptyList(),
) {
    val isPaired: Boolean get() = pairState == PairState.Paired
}
