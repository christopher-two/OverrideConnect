/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import org.junit.Assert
import org.junit.Test

class DeviceStatsTest {
    private val deviceStats = DeviceStats()

    @Test
    fun removeOldEvents_cutoutExists() {
        val key = "kdeconnect.ping"
        val eventsByType = HashMap<String, ArrayList<Long>>().apply {
            val events = arrayListOf(10L, 20L, 30L)
            put(key, events)
        }
        val cutout = 20L
        deviceStats.removeOldEvents(eventsByType, cutout)
        val eventsAfter = eventsByType[key]!!
        Assert.assertNotNull(eventsAfter)
        Assert.assertEquals(2, eventsAfter.size.toLong())
        Assert.assertEquals(20L, eventsAfter[0])
        Assert.assertEquals(30L, eventsAfter[1])
    }

    @Test
    fun removeOldEvents_cutoutDoesntExist() {
        val key = "kdeconnect.ping"
        val eventsByType = HashMap<String, ArrayList<Long>>().apply {
            val events = arrayListOf(10L, 20L, 30L)
            put(key, events)
        }
        val cutout = 25L
        deviceStats.removeOldEvents(eventsByType, cutout)
        val eventsAfter = eventsByType[key]!!
        Assert.assertNotNull(eventsAfter)
        Assert.assertEquals(1, eventsAfter.size.toLong())
        Assert.assertEquals(30L, eventsAfter[0])
    }

    @Test
    fun removeOldEvents_OnlyOldEvents() {
        val key = "kdeconnect.ping"
        val eventsByType = HashMap<String, ArrayList<Long>>().apply {
            val events = arrayListOf(10L, 20L)
            put(key, events)
        }
        val cutout = 25L
        deviceStats.removeOldEvents(eventsByType, cutout)
        val eventsAfter = eventsByType[key]
        Assert.assertNull(eventsAfter)
    }

    @Test
    fun removeOldEvents_OnlyNewEvents() {
        val key = "kdeconnect.ping"
        val eventsByType = HashMap<String, ArrayList<Long>>().apply {
            val events = arrayListOf(10L)
            put(key, events)
        }
        val cutout = 5L
        deviceStats.removeOldEvents(eventsByType, cutout)
        val eventsAfter = eventsByType[key]!!
        Assert.assertNotNull(eventsAfter)
        Assert.assertEquals(1, eventsAfter.size.toLong())
        Assert.assertEquals(10L, eventsAfter[0])
    }
}
