/*
 * SPDX-FileCopyrightText: 2026 Saul Cintero Chocarro <scintero@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.screen.pairing

import org.kde.kdeconnect.ui.compose.model.device.DeviceUiModel

/**
 * Extra data shown on a connected device's hero card. [batteryPercent] is null when unknown;
 * [hasShare] and [hasMpris] tell whether the Share and MPRIS plugins are loaded for that device.
 */
data class ConnectedDeviceExtras(
    val batteryPercent: Int?,
    val hasShare: Boolean,
    val hasMpris: Boolean,
)

data class PairingUiState(
    val isWifiAvailable: Boolean,
    val hasNotificationsPermission: Boolean,
    val hasLocalNetworkPermission: Boolean,
    val isTrustedNetwork: Boolean,
    val hasDuplicateNames: Boolean,
    val connected: List<DeviceUiModel>,
    val available: List<DeviceUiModel>,
    val remembered: List<DeviceUiModel>,
    val isRefreshing: Boolean = false,
    val connectedExtras: Map<String, ConnectedDeviceExtras> = emptyMap(),
)