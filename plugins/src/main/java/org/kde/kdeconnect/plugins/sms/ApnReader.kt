/*
 * SPDX-FileCopyrightText: 2019 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import androidx.annotation.VisibleForTesting

/** Reads how the operator wants the MMS to be sent. */
internal class ApnReader(private val context: Context) {

    /**
     * Get the APN settings of the current APN for the given subscription ID
     *
     * Note that this method is broken after Android 4.2 but starts working again "at some point"
     * After Android 4.2, *reading* APN permissions requires a system permission (WRITE_APN_SETTINGS)
     * Before this, no permission is required
     * At some point after, the permission is not required to read non-sensitive columns (which are the
     * only ones we need)
     * If anyone has a solution to this (which doesn't involve a vendor-sepecific XML), feel free to share!
     *
     * Cobbled together from the [Android sources](https://android.googlesource.com/platform/packages/services/Mms/+/refs/heads/master/src/com/android/mms/service/ApnSettings.java)
     * and some StackOverflow Posts
     * [post 1](https://stackoverflow.com/a/18897139/3723163)
     * [post 2](https://stackoverflow.com/a/7928751/3723163)
     *
     * @return Null if the preferred APN can't be found or doesn't support MMS, otherwise an ApnSetting object
     */
    fun getPreferred(subscriptionId: Int): ApnSetting? = try {
        context.contentResolver.query(
            Uri.withAppendedPath(Telephony.Carriers.CONTENT_URI, "/preferapn/subId/$subscriptionId"),
            arrayOf(
                Telephony.Carriers.TYPE,
                Telephony.Carriers.MMSC,
                Telephony.Carriers.MMSPROXY,
                Telephony.Carriers.MMSPORT,
            ),
            null,
            null,
            Telephony.Carriers.DEFAULT_SORT_ORDER,
        )?.use(::findForMms)
    } catch (e: Exception) {
        // Android can still send the message with its own settings
        Log.e(TAG, "Error encountered while trying to read APNs", e)
        null
    }

    private fun findForMms(cursor: Cursor): ApnSetting? {
        while (cursor.moveToNext()) {
            if (isValidType(cursor.getString(Telephony.Carriers.TYPE), TYPE_MMS)) {
                return ApnSetting(
                    mmsc = cursor.getString(Telephony.Carriers.MMSC) ?: return null,
                    mmsProxyAddress = cursor.getString(Telephony.Carriers.MMSPROXY),
                    // Lots of APN settings have other values, very commonly something like "Not set"
                    mmsProxyPort = cursor.getString(Telephony.Carriers.MMSPORT)?.toIntOrNull() ?: DEFAULT_PROXY_PORT,
                )
            }
        }
        return null
    }

    private fun Cursor.getString(column: String): String? = getString(getColumnIndexOrThrow(column))

    internal companion object {
        private const val TAG = "ApnReader"

        /** Default port should be 80 according to code comment in Android's ApnSettings.java */
        private const val DEFAULT_PROXY_PORT = 80

        /**
         * APN types for data connections.  These are usage categories for an APN
         * entry.  One APN entry may support multiple APN types, eg, a single APN
         * may service regular internet traffic ("default") as well as MMS-specific
         * connections.
         * TYPE_ALL is a special type to indicate that this APN entry can
         * service all data connections.
         * Copied from Android's internal source: https://android.googlesource.com/platform/frameworks/base/+/cd92588/telephony/java/com/android/internal/telephony/PhoneConstants.java
         */
        private const val TYPE_ALL = "*"

        /** APN type for MMS traffic */
        private const val TYPE_MMS = "mms"

        /**
         * Equivalent to https://android.googlesource.com/platform/packages/services/Mms/+/refs/heads/master/src/com/android/mms/service/ApnSettings.java
         * @param types Value of Telephony.Carriers.TYPE for the APN being interrogated. If it's unspecified, it's for all
         */
        @VisibleForTesting
        fun isValidType(types: String?, requestType: String): Boolean =
            types.isNullOrEmpty() || types.split(",").map(String::trim).any { it == requestType || it == TYPE_ALL }
    }
}
