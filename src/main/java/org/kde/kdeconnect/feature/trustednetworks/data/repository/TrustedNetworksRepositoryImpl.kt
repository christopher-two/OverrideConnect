/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.data.repository

import org.kde.kdeconnect.core.common.preferences.observeKeys
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.Flow
import android.content.SharedPreferences
import androidx.core.content.edit
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository

class TrustedNetworksRepositoryImpl(
    private val preferences: SharedPreferences,
) : TrustedNetworksRepository {

    override fun isAnyNetworkTrusted(): Boolean = preferences.getBoolean(KEY_TRUST_ALL_NETWORKS, true)

    override fun observeIsAnyNetworkTrusted(): Flow<Boolean> =
        preferences.observeKeys(setOf(KEY_TRUST_ALL_NETWORKS)).map { isAnyNetworkTrusted() }.distinctUntilChanged()

    override fun setAnyNetworkTrusted(trusted: Boolean) = preferences.edit {
        putBoolean(KEY_TRUST_ALL_NETWORKS, trusted)
    }

    override fun getNetworks(): List<String> =
        preferences.getString(KEY_TRUSTED_NETWORKS, null).orEmpty()
            .split(NETWORK_DELIMITER)
            .filter { it.isNotEmpty() }

    override fun setNetworks(networks: List<String>) = preferences.edit {
        putString(KEY_TRUSTED_NETWORKS, networks.joinToString(NETWORK_DELIMITER))
    }

    private companion object {
        const val KEY_TRUSTED_NETWORKS = "trusted_network_preference"
        const val KEY_TRUST_ALL_NETWORKS = "trust_all_network_preference"
        const val NETWORK_DELIMITER = "\u0000"
    }
}
