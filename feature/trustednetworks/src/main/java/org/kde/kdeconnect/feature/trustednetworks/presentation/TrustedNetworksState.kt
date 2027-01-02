/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

data class TrustedNetworksState(
    val isLoading: Boolean = true,
    val isAnyNetworkTrusted: Boolean = true,
    val networks: List<String> = emptyList(),
    /** The network the user can add to the list, or null if there is none. */
    val addableNetwork: String? = null,
    /** The network the user is being asked to confirm the deletion of. */
    val networkToDelete: String? = null,
    val isLocationPermissionDialogVisible: Boolean = false,
)
