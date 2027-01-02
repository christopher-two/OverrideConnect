/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionNumbersTest {

    @Test
    fun theNewestConnectionIsKeptWithoutNumbers() {
        assertFalse(ConnectionNumbers.shouldKeepCurrent(0, 0))
        assertFalse(ConnectionNumbers.shouldKeepCurrent(0, 1))
        assertFalse(ConnectionNumbers.shouldKeepCurrent(1, 0))
        assertFalse(ConnectionNumbers.shouldKeepCurrent(1, 1))
    }

    /** It's enough that one of the devices was using the current connection for the new one to replace it. */
    @Test
    fun aLaterConnectionReplacesTheCurrentOne() {
        val current = 1000L
        repeat(1000) {
            val sent = ConnectionNumbers.generate(current)
            assertTrue(sent in current + 1..current + ConnectionNumbers.MAX_STEP)
            assertFalse(ConnectionNumbers.shouldKeepCurrent(current, ConnectionNumbers.combine(sent, 1)))
            assertFalse(ConnectionNumbers.shouldKeepCurrent(current, ConnectionNumbers.combine(1, sent)))
        }
    }

    @Test
    fun theNumbersAreCombined() {
        val max = ConnectionNumbers.MAX
        assertEquals(2, ConnectionNumbers.combine(2, 1))
        assertEquals(2, ConnectionNumbers.combine(1, 2))
        assertEquals(max, ConnectionNumbers.combine(1, max))
        assertEquals(0, ConnectionNumbers.combine(1, max + 1))
        assertEquals(0, ConnectionNumbers.combine(1, -1))
        assertEquals(0, ConnectionNumbers.combine(1, 0))
        assertEquals(0, ConnectionNumbers.combine(0, 1))
    }

    @Test
    fun noNumberIsGeneratedWhenItWouldBeTooLarge() {
        val max = ConnectionNumbers.MAX
        assertEquals(0, ConnectionNumbers.generate(max))
        assertTrue(ConnectionNumbers.generate(max - ConnectionNumbers.MAX_STEP) != 0L)
    }

    /** Either [device] sends its identity in [connection], or it receives the peer's and sets the socket. */
    private data class Step(val isSend: Boolean, val device: Int, val connection: Int)

    private fun allOrderings(done: List<Step> = emptyList()): List<List<Step>> {
        val next = listOf(0, 1).flatMap { connection ->
            listOf(0, 1).flatMap { device -> listOf(Step(true, device, connection), Step(false, device, connection)) }
        }.filter {
            it !in done && (it.isSend || (Step(true, 0, it.connection) in done && Step(true, 1, it.connection) in done))
        }
        return if (next.isEmpty()) listOf(done) else next.flatMap { allOrderings(done + it) }
    }

    @Test
    fun bothDevicesChooseTheSameConnectionInAnyOrder() {
        val randomSteps = listOf(listOf(4L, 1L), listOf(2L, 3L)) // What each device adds in each connection
        val orderings = allOrderings()
        assertEquals(1120, orderings.size)
        for (initial in listOf(listOf(0L, 0L), listOf(100L, 100L), listOf(100L, 0L))) {
            for (steps in orderings) {
                val current = initial.toMutableList()
                val sent = List(2) { mutableListOf(0L, 0L) }
                for ((isSend, device, connection) in steps) {
                    if (isSend) {
                        sent[connection][device] = current[device] + randomSteps[connection][device]
                        continue
                    }
                    val number = ConnectionNumbers.combine(sent[connection][device], sent[connection][1 - device])
                    if (!ConnectionNumbers.shouldKeepCurrent(current[device], number)) {
                        current[device] = number
                    }
                }
                assertEquals("$initial $steps", current[0], current[1])
            }
        }
    }
}
