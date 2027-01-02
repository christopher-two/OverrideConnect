/*
 * SPDX-FileCopyrightText: 2019 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.os.Build
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import androidx.annotation.VisibleForTesting
import androidx.core.content.getSystemService

/**
 * Do some fuzzy matching on two phone numbers to determine whether they match
 *
 * @param networkCountryIso Country to assume for numbers without a country code
 */
internal class PhoneNumberMatcher(private val networkCountryIso: String) {

    /** Uses the matcher provided by Android when available (API 31+), otherwise falls back to [areSameCompat] */
    fun areSame(phoneNumber1: String, phoneNumber2: String): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PhoneNumberUtils.areSamePhoneNumber(phoneNumber1, phoneNumber2, networkCountryIso)
        } else {
            areSameCompat(phoneNumber1, phoneNumber2)
        }

    /** This is similar but not identical to SmsHelper::isPhoneNumberMatch in the C++ implementation */
    @VisibleForTesting
    fun areSameCompat(phoneNumber1: String, phoneNumber2: String): Boolean { // Delete me when minSdk >= 31
        val (shorter, longer) = listOf(canonicalize(phoneNumber1), canonicalize(phoneNumber2)).sortedBy(String::length)

        // To decide if a phone number matches:
        // 1. Are they similar lengths? If two numbers are very different, probably one is junk data and should be ignored
        // 2. Is one a superset of the other? Phone number digits get more specific the further towards the end of the string,
        //    so if one phone number ends with the other, it is probably just a more-complete version of the same thing
        // The empty string is not a valid phone number so does not match anything
        return shorter.isNotEmpty() && shorter.length >= 0.75 * longer.length && longer.endsWith(shorter)
    }

    /**
     * Canonicalize a phone number by removing all (valid) non-digit characters
     *
     * Should be equivalent to SmsHelper::canonicalizePhoneNumber in the C++ implementation
     */
    @VisibleForTesting
    fun canonicalize(phoneNumber: String): String =
        phoneNumber.filterNot { it in " -()+" }
            .trimStart('0')
            // If we have stripped away everything, assume this is a special number (and already canonicalized)
            .ifEmpty { phoneNumber }

    companion object {
        /** For the country of the network that the phone is currently registered to. */
        fun create(context: Context): PhoneNumberMatcher =
            PhoneNumberMatcher(context.getSystemService<TelephonyManager>()?.networkCountryIso.orEmpty())
    }
}
