/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.Manifest
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.net.toUri
import androidx.core.os.postDelayed
import java.util.concurrent.ConcurrentHashMap
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect.core.device.LocalDeviceType
import org.kde.kdeconnect_tp.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@LoadablePlugin
class MprisPlugin : Plugin(), KoinComponent {
    private val mediaSession: MprisMediaSession by inject()
    private val albumArtCache: AlbumArtCache by inject()
    private val localDeviceType: LocalDeviceType by inject()

    private val players = ConcurrentHashMap<String, MprisPlayer>()
    private var fallbackPlayer: String? = null
    private var supportAlbumArtPayload = false
    private val playerStatusUpdated = ConcurrentHashMap<String, () -> Unit>()
    private val playerListUpdated = ConcurrentHashMap<String, () -> Unit>()

    /** While the user is looking at the player, there is no need to offer to go on watching. */
    @Volatile
    var isPlayerOnScreen = false

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_mpris)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_mpris_desc)

    override fun getUiButtons(): List<PluginUiButton> = listOf(
        PluginUiButton(
            context.getString(R.string.open_mpris_controls),
            PluginToolTarget.Screen(ToolScreen.Player),
        )
    )

    override val hasSettings: Boolean = true

    override val keepAliveWhenUnreachable: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE

    override fun onCreate() {
        mediaSession.addDevice(this, device.deviceId)

        // Always request the player list so the data is up-to-date
        requestPlayerList()

        albumArtCache.registerPlugin(this)
    }

    override fun onDestroy() {
        players.clear()
        notifyPlayerListUpdated() // The player list will be sent again on reconnection
        albumArtCache.deregisterPlugin(this)
        mediaSession.removeDevice(this, device.deviceId)
    }

    internal fun sendCommand(player: String, method: String, value: String) {
        val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST).apply {
            this["player"] = player
            this[method] = value
        }
        device.sendPacket(np)
    }

    internal fun sendCommand(player: String, method: String, value: Boolean) {
        val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST).apply {
            this["player"] = player
            this[method] = value
        }
        device.sendPacket(np)
    }

    internal fun sendCommand(player: String, method: String, value: Int) {
        val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST).apply {
            this["player"] = player
            this[method] = value
        }
        device.sendPacket(np)
    }

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        if (np.getBoolean("transferringAlbumArt", false)) {
            albumArtCache.payloadToDiskCache(np.getString("albumArtUrl"), np.payload)
            return true
        }

        if (np.has("player")) {
            val playerStatus = players[np.getString("player")]
            if (playerStatus != null) {
                val wasPlaying = playerStatus.isPlaying
                //Note: title, artist and album will not be available for all desktop clients
                playerStatus.title = np.getString("title", playerStatus.title)
                playerStatus.artist = np.getString("artist", playerStatus.artist)
                playerStatus.album = np.getString("album", playerStatus.album)
                playerStatus.url = np.getString("url", playerStatus.url)
                if (isInvalidPlayerUrl(playerStatus.url)) {
                    playerStatus.url = ""
                }
                if (np.has("loopStatus")) {
                    playerStatus.loopStatus = np.getString("loopStatus", playerStatus.loopStatus)
                    playerStatus.isLoopStatusAllowed = true
                }
                if (np.has("shuffle")) {
                    playerStatus.shuffle = np.getBoolean("shuffle", playerStatus.shuffle)
                    playerStatus.isShuffleAllowed = true
                }
                playerStatus.volume = np.getInt("volume", playerStatus.volume)
                playerStatus.length = np.getLong("length", playerStatus.length)
                if (np.has("pos")) {
                    playerStatus.lastPosition = np.getLong("pos", playerStatus.lastPosition)
                    playerStatus.lastPositionTime = SystemClock.elapsedRealtime()
                }
                if (np.has("rate")) {
                    playerStatus.playbackRate = np.getDouble("rate", playerStatus.playbackRate)
                }
                playerStatus.isPlaying = np.getBoolean("isPlaying", playerStatus.isPlaying)
                playerStatus.isPlayAllowed = np.getBoolean("canPlay", playerStatus.isPlayAllowed)
                playerStatus.isPauseAllowed = np.getBoolean("canPause", playerStatus.isPauseAllowed)
                playerStatus.isStopAllowed = np.getBoolean("canStop", playerStatus.isStopAllowed)
                playerStatus.isGoNextAllowed = np.getBoolean("canGoNext", playerStatus.isGoNextAllowed)
                playerStatus.isGoPreviousAllowed = np.getBoolean("canGoPrevious", playerStatus.isGoPreviousAllowed)
                playerStatus.seekAllowed = np.getBoolean("canSeek", playerStatus.seekAllowed)
                val newAlbumArtUrlString = np.getString("albumArtUrl", playerStatus.albumArtUrl)
                val newAlbumArtUrl = newAlbumArtUrlString.toUri()
                if (newAlbumArtUrl.scheme in AlbumArtCache.ALLOWED_SCHEMES) {
                    playerStatus.albumArtUrl = newAlbumArtUrl.toString()
                } else {
                    Log.w(TAG, "Invalid album art URL: $newAlbumArtUrlString")
                    playerStatus.albumArtUrl = ""
                }

                notifyPlayerStatusUpdated()

                // Check to see if a stream has stopped playing and we should deliver a notification
                if (np.has("isPlaying") && !playerStatus.isPlaying && wasPlaying && !isPlayerOnScreen) {
                    showContinueWatchingNotification(playerStatus)
                }
            }
        }

        // Remember if the connected device support album art payloads
        supportAlbumArtPayload = np.getBoolean("supportAlbumArtPayload", supportAlbumArtPayload)

        val newPlayerList = np.getStringList("playerList")
        if (newPlayerList != null) {
            fallbackPlayer = np.getStringOrNull("fallbackPlayer")
            var equals = true
            newPlayerList.filter { !players.containsKey(it) }.forEach { newPlayer ->
                equals = false
                val player = MprisPlayer(this).apply {
                    playerName = newPlayer
                }
                players[newPlayer] = player
                // Immediately ask for the data of this player
                requestPlayerStatus(newPlayer)
            }
            val iter = players.entries.iterator()
            iter.forEach {
                val oldPlayer = it.key
                val found = newPlayerList.any { newPlayer -> newPlayer == oldPlayer }
                if (!found) {
                    // Player got removed
                    equals = false
                    iter.remove()
                    val playerStatus = it.value
                    if (playerStatus.isPlaying) {
                        showContinueWatchingNotification(playerStatus)
                    }
                }
            }
            if (!equals) {
                notifyPlayerListUpdated()
            }
        }

        return true
    }

    private fun isInvalidPlayerUrl(url: String): Boolean {
        // Not a valid video URL. Can happen when an on-hover preview is playing.
        return url == "https://www.youtube.com/" || url == "https://www.youtube.com/tv#/"
    }

    private fun showContinueWatchingNotification(playerStatus: MprisPlayer) {
        if (playerStatus.playStartTime + MIN_PLAY_MS > SystemClock.elapsedRealtime()) {
            // Playback was too short
            return
        }
        Handler(Looper.getMainLooper()).postDelayed(SONG_GAP_MS) {
            val url = playerStatus.getHttpUrl()
            val isWanted = preferences.getBoolean(context.getString(R.string.mpris_keepwatching_key), true)
            // If it's playing again, it was probably just the gap between songs
            if (!playerStatus.isPlaying && url != null && isWanted) {
                ContinueWatchingNotification(context, localDeviceType).show(playerStatus.title, url, playerStatus.position)
            }
        }
    }

    override val supportedPacketTypes: Array<String> = arrayOf(PACKET_TYPE_MPRIS)

    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_MPRIS_REQUEST)

    fun setPlayerStatusUpdatedHandler(id: String, callback: () -> Unit) {
        playerStatusUpdated[id] = callback
        callback()
    }

    fun removePlayerStatusUpdatedHandler(id: String) {
        playerStatusUpdated.remove(id)
    }

    fun notifyPlayerStatusUpdated() {
        for ((key, callback) in playerStatusUpdated) {
            try {
                callback()
            } catch(e: Exception) {
                Log.e(TAG, "Exception", e)
                playerStatusUpdated.remove(key)
            }
        }
    }

    fun setPlayerListUpdatedHandler(id: String, callback: () -> Unit) {
        playerListUpdated[id] = callback
        callback()
    }

    fun removePlayerListUpdatedHandler(id: String) {
        playerListUpdated.remove(id)
    }

    fun notifyPlayerListUpdated() {
        for ((key, callback) in playerListUpdated) {
            try {
                callback()
            } catch(e: Exception) {
                Log.e(TAG, "Exception", e)
                playerListUpdated.remove(key)
            }
        }
    }

    val playerList: List<String>
        get() = players.keys.sortedWith(compareBy({ it == fallbackPlayer }, { it }))

    fun getPlayerStatus(player: String?): MprisPlayer? = player?.let { players[it] }

    val playingPlayer: MprisPlayer?
        /**
         * Returns a playing mpris player if any exist
         *
         * @return null if no players are playing, a playing player otherwise
         */
        get() = players.values.filter(MprisPlayer::isPlaying).minByOrNull { it.playerName == fallbackPlayer }

    fun hasPlayer(player: MprisPlayer): Boolean = players.containsValue(player)

    private fun requestPlayerList() {
        val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST).apply {
            this["requestPlayerList"] = true
        }
        device.sendPacket(np)
    }

    private fun requestPlayerStatus(player: String) {
        val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST).apply {
            this["player"] = player
            this["requestNowPlaying"] = true
            this["requestVolume"] = true
        }
        device.sendPacket(np)
    }

    /** The cover at [url], or null if it isn't here yet. Then it's asked for, and [fetchedAlbumArt] tells when it is. */
    internal fun getAlbumArt(url: String, playerName: String): Bitmap? = albumArtCache.getAlbumArt(url, this, playerName)

    fun fetchedAlbumArt(url: String, albumArt: Bitmap) {
        val matchingPlayers = players.values.filter { player -> url == player.albumArtUrl }
        if (matchingPlayers.isNotEmpty()) {
            for (player in matchingPlayers) {
                player.fetchedAlbumArt = url to albumArt
            }
            notifyPlayerStatusUpdated()
        }
    }

    fun askTransferAlbumArt(url: String, playerName: String?): Boolean {
        // First check if the remote supports transferring album art
        if (!supportAlbumArtPayload) return false
        if (url.isEmpty()) return false

        val player = getPlayerStatus(playerName) ?: return false

        if (player.albumArtUrl == url) {
            val np = NetworkPacket(PACKET_TYPE_MPRIS_REQUEST)
            np["player"] = player.playerName
            np["albumArtUrl"] = url
            device.sendPacket(np)
            return true
        }
        return false
    }

    override val optionalPermissions: Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        arrayOf()
    }

    override val optionalPermissionExplanation: Int = R.string.mpris_notifications_explanation

    companion object {
        private const val TAG = "MprisPlugin"
        private const val PACKET_TYPE_MPRIS = "kdeconnect.mpris"
        private const val PACKET_TYPE_MPRIS_REQUEST = "kdeconnect.mpris.request"

        /** What has played for less than this isn't worth going on with. */
        private const val MIN_PLAY_MS = 5_000L

        /** Some players stop for a moment between two songs. */
        private const val SONG_GAP_MS = 500L
    }
}
