/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import kotlinx.coroutines.flow.Flow

/**
 * Decides whether this device may be discovered on the network it is connected to.
 *
 * The connection layer and several features ask this question, so the contract lives in core and the
 * trusted networks feature implements it.
 */
interface NetworkTrustPolicy {

    /** True when every network is trusted, so the list of trusted networks is not used. */
    fun isAnyNetworkTrusted(): Boolean

    /** Emits the current value and then every change. */
    fun observeIsAnyNetworkTrusted(): Flow<Boolean>

    fun isCurrentNetworkTrusted(): Boolean
}
