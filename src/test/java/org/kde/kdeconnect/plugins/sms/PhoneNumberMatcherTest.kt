/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import org.junit.Assert
import org.junit.Test

class PhoneNumberMatcherTest {
    private val matcher = PhoneNumberMatcher("US")

    @Test
    fun canonicalizePhoneNumber() {
        val phoneNumbers = mapOf(
            "12025550173" to "+1-202-555-0173",     // US number
            "447911123456" to "+44 7911 123456",    // UK mobile number
            "33142685300" to "+33 1 42 68 53 00",   // France number with spaces
            "919876543210" to "+91-9876543210",     // India number with dashes
            "61400123456" to "(+61) 400 123 456",   // Australia number with country code in parentheses
            "81312345678" to "+81-3-1234-5678",     // Japan number with dashes
            "5511912345678" to "+55 (11) 91234-5678", // Brazil mobile with parentheses
            "4930123456" to "+49 30 123456",        // Germany number with spaces
            "861012345678" to "+86 10 1234 5678",   // China number with spaces
            "34600123456" to "+34 600 123 456",     // Spain mobile number
            "74951234567" to "+7 495 123-45-67",    // Russia number with dashes
            "6512345678" to "+65 1234 5678",        // Singapore number
        )

        for ((expected, input) in phoneNumbers) {
            val result = matcher.canonicalize(input)
            Assert.assertEquals(expected, result)
        }
    }

    @Test
    fun isPhoneNumberMatchCompat() {
        val localNumber = "+1-202-555-0173"

        // Exact match
        Assert.assertTrue(matcher.areSameCompat(localNumber, "+12025550173"))
        // Different formatting of the same number
        Assert.assertTrue(matcher.areSameCompat(localNumber, "+1 (202) 555-0173"))
        // Localized area-code match (10 digits >= 75% of 11 digits)
        Assert.assertTrue(matcher.areSameCompat(localNumber, "2025550173"))
        // Numbers that are too short (< 75% length ratio) are discarded
        Assert.assertFalse(matcher.areSameCompat(localNumber, "5550173"))
        // Non match
        Assert.assertFalse(matcher.areSameCompat(localNumber, "12025550199"))
        Assert.assertFalse(matcher.areSameCompat(localNumber, ""))
    }

    @Test
    fun removesDuplicatesAcrossFormats() {
        val phoneNumbers = listOf("+1-202-555-0173", "2025550173", "+12025550173", "+1-202-555-0199")

        Assert.assertEquals(listOf("+1-202-555-0173", "+1-202-555-0199"), phoneNumbers.withoutDuplicates(matcher))
    }
}
