/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.annotation.SuppressLint
import android.os.SystemClock

internal class PacketStats {
    val createdAtMillis: Long = SystemClock.elapsedRealtime()
    val receivedByType: HashMap<String, ArrayList<Long>> = HashMap()
    val sentSuccessfulByType: HashMap<String, ArrayList<Long>> = HashMap()
    val sentFailedByType: HashMap<String, ArrayList<Long>> = HashMap()

    @get:SuppressLint("NewApi") // We use core library desugar
    val summaries: Collection<PacketTypeCount>
        get() {
            val countsByType: MutableMap<String, PacketTypeCount> = HashMap()
            for ((key, value) in receivedByType) {
                val summary = countsByType.computeIfAbsent(key) { packetType -> PacketTypeCount(packetType) }
                summary.received += value.size
                summary.total += value.size
            }
            for ((key, value) in sentSuccessfulByType) {
                val summary = countsByType.computeIfAbsent(key) { packetType -> PacketTypeCount(packetType) }
                summary.sentSuccessful += value.size
                summary.total += value.size
            }
            for ((key, value) in sentFailedByType) {
                val summary = countsByType.computeIfAbsent(key) { packetType -> PacketTypeCount(packetType) }
                summary.sentFailed += value.size
                summary.total += value.size
            }
            return countsByType.values
        }
}
