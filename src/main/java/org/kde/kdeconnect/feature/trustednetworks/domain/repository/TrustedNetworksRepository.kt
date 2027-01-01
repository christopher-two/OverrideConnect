/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.repository

import kotlinx.coroutines.flow.Flow

/** The choices of the user about which networks to trust. */
interface TrustedNetworksRepository {

    fun isAnyNetworkTrusted(): Boolean

    /** Emits the current value and then every change. */
    fun observeIsAnyNetworkTrusted(): Flow<Boolean>

    fun setAnyNetworkTrusted(trusted: Boolean)

    fun getNetworks(): List<String>

    fun setNetworks(networks: List<String>)
}
