/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import org.junit.Assert
import org.junit.Test

class ApnReaderTest {
    @Test
    fun isValidApnType() {
        val apnTypes = mapOf(
            // Valid combinations
            Pair("mms,supl", "mms") to true,
            Pair("mms,*", "") to true,
            Pair("", "hipri") to true,
            Pair("mms,hipri", "mms") to true,
            Pair("default,mms,dun", "dun") to true,
            // Invalid combinations
            Pair("mms,supl", "default") to false,
            Pair("hipri,supl", "*") to false,
            Pair("supl", "mms") to false,
            Pair("mms,supl", "default") to false,
        )

        for ((input, expected) in apnTypes) {
            val result = ApnReader.isValidType(input.first, input.second)
            val message = "Expected $expected for $input, but got $result"
            Assert.assertEquals(message, expected, result)
        }
    }
}
