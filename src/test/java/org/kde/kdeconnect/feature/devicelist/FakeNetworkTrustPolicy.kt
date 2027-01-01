/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy

class FakeNetworkTrustPolicy(
    var isNetworkTrusted: Boolean = true,
    isAnyNetworkTrusted: Boolean = true,
) : NetworkTrustPolicy {

    val isAnyNetworkTrusted = MutableStateFlow(isAnyNetworkTrusted)

    override fun isAnyNetworkTrusted(): Boolean = isAnyNetworkTrusted.value

    override fun observeIsAnyNetworkTrusted(): Flow<Boolean> = isAnyNetworkTrusted

    override fun isCurrentNetworkTrusted(): Boolean = isNetworkTrusted
}
