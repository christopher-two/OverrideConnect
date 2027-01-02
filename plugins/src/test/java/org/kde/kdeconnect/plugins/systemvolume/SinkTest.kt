/*
 * SPDX-FileCopyrightText: 2027 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.systemvolume

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class SinkTest {

    private val sink = Sink(
        Json.parseToJsonElement(
            """{"name":"a","volume":10,"muted":false,"description":"A","maxVolume":100}""",
        ),
    )

    @Test
    fun aListenerCanGoAwayWhileItIsNotified() {
        var updates = 0
        sink.addListener(object : SinkUpdateListener {
            override fun updateSink(sink: Sink) {
                updates++
                sink.removeListener(this)
            }
        })

        sink.setVolume(20)
        sink.setVolume(30)

        assertEquals(1, updates)
    }
}
