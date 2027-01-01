/*
 * SPDX-FileCopyrightText: 2019 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.core.content.getSystemService

/**
 * Class representing a phone number which is assigned to the current device
 */
data class LocalPhoneNumber(
    val number: String,
    /**
     * The subscription ID to which this phone number belongs
     */
    val subscriptionID: Int,
) {
    override fun toString(): String = number

    companion object {
        private const val TAG = "LocalPhoneNumber"

        /**
         * The ones of each SIM card, except those that the phone doesn't know.
         *
         * Make sure that you have the READ_PHONE_STATE permission!
         */
        @Throws(SecurityException::class)
        fun getAll(context: Context): List<LocalPhoneNumber> {
            val subscriptions = context.getSystemService<SubscriptionManager>()?.activeSubscriptionInfoList
            if (subscriptions == null) {
                Log.w(TAG, "There is no SIM card inserted")
                return emptyList()
            }
            return subscriptions.mapNotNull { subscription ->
                subscription.number?.let { LocalPhoneNumber(it, subscription.subscriptionId) }
            }
        }
    }
}
