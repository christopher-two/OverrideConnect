/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.graphics.Bitmap
import android.os.SystemClock
import org.kde.kdeconnect.core.device.Device

/** A player of the other device, as it last told about it. */
class MprisPlayer internal constructor(private val plugin: MprisPlugin) {
    var playerName: String = ""
        internal set
    var isPlaying: Boolean = false
        internal set(value) {
            if (value && !field) {
                playStartTime = SystemClock.elapsedRealtime()
            }
            field = value
        }
    var playStartTime: Long = 0L
        internal set
    var title: String = ""
        internal set
    var artist: String = ""
        internal set
    var album: String = ""
        internal set
    internal var albumArtUrl: String = ""
        set(value) {
            if (value != field) {
                fetchedAlbumArt = null
            }
            field = value
        }
    /**
     * The album art delivered by [AlbumArtCache], together with the url it was fetched from
     */
    internal var fetchedAlbumArt: Pair<String, Bitmap>? = null
    internal var url: String = ""
    var loopStatus: String = ""
        internal set
    var isLoopStatusAllowed: Boolean = false
        internal set
    var shuffle: Boolean = false
        internal set
    var isShuffleAllowed: Boolean = false
        internal set
    var volume: Int = 50
        internal set
    var length: Long = -1
        internal set
    var lastPosition: Long = 0
        internal set
    var lastPositionTime: Long
        internal set
    var isPlayAllowed: Boolean = true
        internal set
    var isPauseAllowed: Boolean = true
        internal set
    var isStopAllowed: Boolean = true
        internal set
    var isGoNextAllowed: Boolean = true
        internal set
    var isGoPreviousAllowed: Boolean = true
        internal set
    var seekAllowed: Boolean = true
        internal set

    init {
        lastPositionTime = SystemClock.elapsedRealtime()
    }

    val isSpotify: Boolean
        get() = playerName.equals("spotify", ignoreCase = true)

    val isSeekAllowed: Boolean
        get() = seekAllowed && length >= 0 && position >= 0

    /**
     * Returns the album art (if available). Note that this can return null even if albumArtUrl is set
     *
     * @return The album art, or null if not available
     */
    fun getAlbumArt(): Bitmap? {
        fetchedAlbumArt?.let { (url, bitmap) ->
            if (url == albumArtUrl) return bitmap
        }
        return plugin.getAlbumArt(albumArtUrl, playerName)
    }

    fun getHttpUrl(): String? {
        return url.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    }

    val isSetVolumeAllowed: Boolean
        get() = volume > -1

    var playbackRate: Double = 1.0
        internal set

    val position: Long
        get() = if (isPlaying) {
            lastPosition + ((SystemClock.elapsedRealtime() - lastPositionTime) * playbackRate).toLong()
        } else {
            lastPosition
        }

    fun sendPlayPause() {
        if (isPauseAllowed || isPlayAllowed) {
            plugin.sendCommand(playerName, "action", "PlayPause")
        }
    }

    fun sendPlay() {
        if (isPlayAllowed) {
            plugin.sendCommand(playerName, "action", "Play")
        }
    }

    fun sendPause() {
        if (isPauseAllowed) {
            plugin.sendCommand(playerName, "action", "Pause")
        }
    }

    fun sendStop() {
        plugin.sendCommand(playerName, "action", "Stop")
    }

    fun sendPrevious() {
        if (isGoPreviousAllowed) {
            plugin.sendCommand(playerName, "action", "Previous")
        }
    }

    fun sendNext() {
        if (isGoNextAllowed) {
            plugin.sendCommand(playerName, "action", "Next")
        }
    }

    fun sendSetLoopStatus(loopStatus: String) {
        plugin.sendCommand(playerName, "setLoopStatus", loopStatus)
    }

    fun sendSetShuffle(shuffle: Boolean) {
        plugin.sendCommand(playerName, "setShuffle", shuffle)
    }

    fun sendSetVolume(volume: Int) {
        if (isSetVolumeAllowed) {
            plugin.sendCommand(playerName, "setVolume", volume)
        }
    }

    fun sendSetPosition(position: Int) {
        if (isSeekAllowed) {
            plugin.sendCommand(playerName, "SetPosition", position)

            moveTo(position.toLong())
        }
    }

    fun sendSeek(offset: Int) {
        if (isSeekAllowed) {
            plugin.sendCommand(playerName, "Seek", offset)
            moveTo((position + offset / US_PER_MS).coerceIn(0, length.coerceAtLeast(0)))
        }
    }

    /** What was asked for shows at once, and the other device corrects it when it answers. */
    private fun moveTo(position: Long) {
        lastPosition = position
        lastPositionTime = SystemClock.elapsedRealtime()
        plugin.notifyPlayerStatusUpdated()
    }

    val device: Device
        get() = plugin.device

    private companion object {
        const val US_PER_MS = 1_000
    }
}
