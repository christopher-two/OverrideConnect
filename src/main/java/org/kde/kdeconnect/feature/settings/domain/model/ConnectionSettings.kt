/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.model

data class ConnectionSettings(
    val isAnyNetworkTrusted: Boolean,
    val customHostCount: Int,
    val isBluetoothEnabled: Boolean,
)
