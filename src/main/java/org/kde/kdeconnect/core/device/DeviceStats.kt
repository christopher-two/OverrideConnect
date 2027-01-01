/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.annotation.SuppressLint
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import java.util.concurrent.TimeUnit

/** Counts what was sent to each device and received from it lately. */
class DeviceStats {
    private val eventsByDevice: MutableMap<String, PacketStats> = HashMap()
    private var nextCleanup = SystemClock.elapsedRealtime() + CLEANUP_INTERVAL_MILLIS

    @Synchronized
    @RequiresApi(api = Build.VERSION_CODES.N)
    fun getStatsForDevice(deviceId: String): String {
        cleanupIfNeeded()

        val packetStats = eventsByDevice[deviceId] ?: return ""

        return buildString {
            val timeInMillis =
                minOf((SystemClock.elapsedRealtime() - packetStats.createdAtMillis), EVENT_KEEP_WINDOW_MILLIS)
            val hours = TimeUnit.MILLISECONDS.toHours(timeInMillis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(timeInMillis) % 60
            append("From last ")
            append(hours)
            append("h ")
            append(minutes)
            append("m\n\n")

            packetStats.summaries
                .sortedByDescending { it.total }
                .forEach { count ->
                append(count.packetType.removePrefix("kdeconnect."))
                append("\n• ")
                append(count.received)
                append(" received\n• ")
                append(count.sentSuccessful + count.sentFailed)
                append(" sent (")
                append(count.sentFailed)
                append(" failed)\n")
            }
        }
    }

    @Synchronized
    @SuppressLint("NewApi") // We use core library desugar
    fun countReceived(deviceId: String, packetType: String) {
        eventsByDevice
            .computeIfAbsent(deviceId) { PacketStats() }
            .receivedByType
            .computeIfAbsent(packetType) { ArrayList() }
            .add(SystemClock.elapsedRealtime())
        cleanupIfNeeded()
    }

    @Synchronized
    @SuppressLint("NewApi") // We use core library desugar
    fun countSent(deviceId: String, packetType: String, success: Boolean) {
        val packetStats = eventsByDevice.computeIfAbsent(deviceId) { PacketStats() }
        val sentByType = if (success) packetStats.sentSuccessfulByType else packetStats.sentFailedByType
        sentByType
            .computeIfAbsent(packetType) { ArrayList() }
            .add(SystemClock.elapsedRealtime())
        cleanupIfNeeded()
    }

    @Synchronized
    private fun cleanupIfNeeded() {
        val now = SystemClock.elapsedRealtime()
        if (now <= nextCleanup) return
        Log.i("PacketStats", "Doing periodic cleanup")
        val cutoutTimestamp = now - EVENT_KEEP_WINDOW_MILLIS
        for (de in eventsByDevice.values) {
            removeOldEvents(de.receivedByType, cutoutTimestamp)
            removeOldEvents(de.sentFailedByType, cutoutTimestamp)
            removeOldEvents(de.sentSuccessfulByType, cutoutTimestamp)
        }
        nextCleanup = now + CLEANUP_INTERVAL_MILLIS
    }

    @VisibleForTesting
    fun removeOldEvents(eventsByType: HashMap<String, ArrayList<Long>>, cutoutTimestamp: Long) {
        val iterator = eventsByType.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val events = entry.value

            var index = events.binarySearch(cutoutTimestamp)
            if (index < 0) {
                index = -(index + 1) // Convert the negative index to insertion point
            }

            if (index < events.size) {
                events.subList(0, index).clear()
            } else {
                iterator.remove() // No element greater than the threshold
            }
        }
    }

    private companion object {
        /** Keep 24 hours of events. */
        const val EVENT_KEEP_WINDOW_MILLIS: Long = 24 * 60 * 60 * 1000

        /** Delete the old ones every 6 hours. */
        const val CLEANUP_INTERVAL_MILLIS = EVENT_KEEP_WINDOW_MILLIS / 4
    }
}
