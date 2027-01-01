/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionRateLimiterTest {

    private val time = TestTimeSource()
    private val limiter = ConnectionRateLimiter<String>(time)

    @Test
    fun anAttemptHasToWaitASecondSinceTheLastAcceptedOne() {
        assertFalse(limiter.isTooSoon("a"))
        time += 600.milliseconds
        assertTrue(limiter.isTooSoon("a"))
        time += 400.milliseconds // The refused one doesn't count
        assertFalse(limiter.isTooSoon("a"))
    }

    @Test
    fun eachOneHasItsOwnWait() {
        assertFalse(limiter.isTooSoon("a"))
        assertFalse(limiter.isTooSoon("b"))
    }

    @Test
    fun manyOthersDoNotMakeItForgetTheRecentOnes() {
        repeat(300) { limiter.isTooSoon("old$it") }
        time += 1100.milliseconds
        limiter.isTooSoon("a")
        limiter.isTooSoon("b")
        assertTrue(limiter.isTooSoon("a"))
    }
}
