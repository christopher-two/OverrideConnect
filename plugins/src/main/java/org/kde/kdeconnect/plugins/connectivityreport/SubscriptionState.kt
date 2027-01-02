/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.connectivityreport

import android.annotation.SuppressLint
import android.os.Build
import android.telephony.ServiceState
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi

@SuppressLint("MissingPermission") // The plugin only works with the permission to read the phone state
data class SubscriptionState(
    var signalStrength: Int = 0,
    var networkType: String = "Unknown",
    var isOff: Boolean = false,
    var name: String? = null,
    var slot: Int = -1
) {
    @RequiresApi(Build.VERSION_CODES.P)
    constructor(tm: TelephonyManager) : this(
        MobileSignal.signalStrengthToLevel(tm.signalStrength),
        MobileSignal.networkTypeToString(tm.dataNetworkType),
        tm.serviceState?.state == ServiceState.STATE_POWER_OFF
    )
}
