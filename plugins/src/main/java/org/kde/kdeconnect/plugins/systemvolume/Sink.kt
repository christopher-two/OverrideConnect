/*
 * SPDX-FileCopyrightText: 2018 Nicolas Fella <nicolas.fella@gmx.de>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.systemvolume

import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.math.roundToInt
import org.kde.kdeconnect.core.protocol.ProtocolJson.json

class Sink {
    @Serializable
    private class SinkInfo(
        val name: String,
        val volume: Double,
        val muted: Boolean,
        val description: String,
        val maxVolume: Double,
        val enabled: Boolean = false,
    )

    var volume: Int
        private set
    val description: String
    val name: String
    var mute: Boolean
        private set
    val maxVolume: Int
    private var enabled: Boolean
    // Listeners come and go while another thread notifies them of the changes
    private val listeners = CopyOnWriteArrayList<SinkUpdateListener>()

    @Throws(SerializationException::class)
    constructor(obj: JsonElement) {
        val info = json.decodeFromJsonElement<SinkInfo>(obj)
        name = info.name
        volume = info.volume.roundToInt()
        mute = info.muted
        description = info.description
        maxVolume = info.maxVolume.roundToInt()
        enabled = info.enabled
    }

    fun setVolume(volume: Int) {
        this.volume = volume
        updateListeners()
    }

    fun isMute(): Boolean {
        return mute
    }

    fun setMute(mute: Boolean) {
        this.mute = mute
        updateListeners()
    }

    var isDefault: Boolean
        get() = enabled
        set(enable) {
            this.enabled = enable
            updateListeners()
        }

    fun addListener(l: SinkUpdateListener) {
        listeners.addIfAbsent(l)
    }

    fun removeListener(l: SinkUpdateListener) {
        listeners.remove(l)
    }

    private fun updateListeners() {
        for (l in listeners) {
            l.updateSink(this)
        }
    }
}
