/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

sealed interface TrustedNetworksAction {
    data class TrustAnyNetworkChange(val trusted: Boolean) : TrustedNetworksAction
    data class AddNetwork(val network: String) : TrustedNetworksAction

    data class RequestDeletion(val network: String) : TrustedNetworksAction
    data object ConfirmDeletion : TrustedNetworksAction
    data object DismissDeletion : TrustedNetworksAction

    data object AcceptLocationPermissionDialog : TrustedNetworksAction
    data object DismissLocationPermissionDialog : TrustedNetworksAction
    data object LocationPermissionGranted : TrustedNetworksAction
}
