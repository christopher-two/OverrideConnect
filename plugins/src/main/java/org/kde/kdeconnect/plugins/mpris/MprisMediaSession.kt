/*
 * SPDX-FileCopyrightText: 2017 Matthijs Tijink <matthijstijink@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.service.notification.StatusBarNotification
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.media.VolumeProviderCompat
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.plugins.R
import org.kde.kdeconnect.plugins.notifications.NotificationListener
import org.kde.kdeconnect.plugins.notifications.NotificationReceiver
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumeProvider
import org.kde.kdeconnect.plugins.systemvolume.ProviderStateListener
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

/**
 * Controls the mpris media control notification
 *
 * There are two parts to this:
 * - The notification (with buttons etc.)
 * - The media session (via MediaSessionCompat; for lock screen control on
 * older Android version. And in the future for lock screen album covers)
 */
class MprisMediaSession(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    private val notificationFactory: MprisNotificationFactory,
) : OnSharedPreferenceChangeListener, NotificationListener, ProviderStateListener {

    private var spotifyRunning = false

    // Holds the player displayed in the notification
    private var currentShowingPlayer: MprisPlayer? = null

    // Keep the device preference when the notification and current player are cleared
    private var lastShowingDeviceId: String? = null

    // Holds the device ids for which we can display a notification
    private val mprisDevices = HashSet<String>()

    private var mediaSession: MediaSessionCompat? = null

    /** Created with the first player, and thrown away with the notification. */
    private var volumeProvider: SystemVolumeProvider? = null
    private var activeVolumeProvider: SystemVolumeProvider? = null
    private val fixedVolumeProvider = object : VolumeProviderCompat(VOLUME_CONTROL_FIXED, 0, 0) {}

    // Callback for control via the media session API
    private val mediaSessionCallback: MediaSessionCompat.Callback = object : MediaSessionCompat.Callback() {
        override fun onPlay() {
            currentShowingPlayer?.sendPlay()
        }

        override fun onPause() {
            currentShowingPlayer?.sendPause()
        }

        override fun onSkipToNext() {
            currentShowingPlayer?.sendNext()
        }

        override fun onSkipToPrevious() {
            currentShowingPlayer?.sendPrevious()
        }

        override fun onSeekTo(pos: Long) {
            currentShowingPlayer?.sendSetPosition(pos.toInt())
        }
    }

    /**
     * Called by the mpris plugin when it wants media control notifications for its device
     *
     * Can be called multiple times, once for each device
     *
     * @param plugin  The mpris plugin
     * @param device  The device id
     */
    fun addDevice(plugin: MprisPlugin, device: String) {
        val wasEmpty = mprisDevices.isEmpty()
        mprisDevices.add(device)
        if (wasEmpty) {
            val prefs = DefaultPreferences.get(context)
            prefs.registerOnSharedPreferenceChangeListener(this)

            NotificationReceiver.RunCommand(context) { service: NotificationReceiver ->
                service.addListener(this@MprisMediaSession)
            }
        }

        plugin.setPlayerListUpdatedHandler("media_notification", ::updateMediaNotification)
        plugin.setPlayerStatusUpdatedHandler("media_notification", ::updateMediaNotification)
    }

    /**
     * Called when a device disconnects/does not want notifications anymore
     *
     * Can be called multiple times, once for each device
     *
     * @param plugin  The mpris plugin
     * @param device The device id
     */
    fun removeDevice(plugin: MprisPlugin, device: String) {
        mprisDevices.remove(device)
        plugin.removePlayerStatusUpdatedHandler("media_notification")
        plugin.removePlayerListUpdatedHandler("media_notification")
        if (currentShowingPlayer?.device?.deviceId == device) {
            currentShowingPlayer = null
        }
        if (lastShowingDeviceId == device) {
            lastShowingDeviceId = null
        }
        updateMediaNotification()

        volumeProvider?.setPlugin(null)
        volumeProvider?.removeStateListener(this)

        if (mprisDevices.isEmpty()) {
            val prefs = DefaultPreferences.get(context)
            prefs.unregisterOnSharedPreferenceChangeListener(this)

            NotificationReceiver.RunCommand(context) { service ->
                service.removeListener(this@MprisMediaSession)
            }
        }
    }

    /**
     * Finds which device+player we're going to use in the notification
     *
     * Prefers playing devices/mpris players, but tries to keep displaying the same
     * player and device, while possible.
     */
    private fun findPlayer(): MprisPlayer? {
        val currentPlayer = currentShowingPlayer
        val currentDevice = currentPlayer?.device ?: lastShowingDeviceId
            ?.takeIf(mprisDevices::contains)
            ?.let(deviceRepository::getDevice)

        // First try the previously displayed player (if still playing) or the previous displayed device (otherwise)
        if (currentDevice != null) {
            val playingPlayer = currentPlayer?.takeIf { it.isPlaying }
            val player = getPlayerFromDevice(currentDevice, playingPlayer)
            if (player != null) {
                return player
            }
        }

        // Try a different player from another device
        for (otherDevice in deviceRepository.getDevices()) {
            val player = getPlayerFromDevice(otherDevice, null)
            if (player != null) {
                return player
            }
        }

        // So no player is playing. Try the previously displayed player again
        //  This will succeed if it's paused:
        //  that allows pausing and subsequently resuming via the notification
        if (currentDevice != null) {
            val player = getPlayerFromDevice(currentDevice, currentPlayer)
            if (player != null) {
                return player
            }
        }

        return null
    }

    private fun getPlayerFromDevice(device: Device, preferredPlayer: MprisPlayer?): MprisPlayer? {
        if (!mprisDevices.contains(device.deviceId)) return null

        val plugin = device.getPlugin<MprisPlugin>() ?: return null
        // First try the preferred player, if supplied & available, otherwise, accept any playing player
        val player = preferredPlayer?.takeIf(plugin::hasPlayer)
            ?: plugin.playingPlayer
            ?: return null
        return player.takeIf(::shouldShowPlayer)
    }

    private fun shouldShowPlayer(player: MprisPlayer): Boolean {
        return !(player.isSpotify && spotifyRunning)
    }

    private fun updateRemoteDeviceVolumeControl(device: Device) {
        val plugin = device.getPlugin<SystemVolumePlugin>()
        val provider = volumeProvider ?: SystemVolumeProvider().also { volumeProvider = it }
        provider.setPlugin(plugin)
        provider.addStateListener(this)
    }

    /**
     * Update the media control notification
     */
    private fun updateMediaNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionResult = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (permissionResult != PackageManager.PERMISSION_GRANTED) {
                Log.i(TAG, "No permission to post notifications, closed.")
                closeMediaNotification()
                return
            }
        }

        val prefs = DefaultPreferences.get(context)
        if (!prefs.getBoolean(context.getString(R.string.mpris_notification_key), true)) {
            // If the user disabled the media notification, do not show it
            closeMediaNotification()
            return
        }

        val player = findPlayer()
        if (player == null) {
            // If the player disappeared (and no other playing one found), just remove the notification
            closeMediaNotification()
            return
        }

        updateRemoteDeviceVolumeControl(player.device)
        val cover = player.getAlbumArt()

        synchronized(this) {
            val mediaSession = mediaSession ?: MediaSessionCompat(context, MPRIS_MEDIA_SESSION_TAG).apply {
                setCallback(mediaSessionCallback, Handler(context.mainLooper))
            }
            configureRemotePlayback(mediaSession)
            // HyperOS 2 pauses our session when another app starts playing, unless it has no metadata. The system
            // media controls will use the title, text and icon of the notification instead, but won't have a seek bar.
            // It can go when Xiaomi fixes it. See https://bugs.kde.org/530731
            mediaSession.setMetadata(
                if (isHyperOs) MediaMetadataCompat.Builder().build() else player.toMediaMetadata(cover)
            )
            mediaSession.setPlaybackState(player.toPlaybackState())
            mediaSession.isActive = true
            this.mediaSession = mediaSession
            context.getSystemService<NotificationManager>()?.notify(
                MPRIS_MEDIA_NOTIFICATION_ID,
                notificationFactory.create(player, cover, mediaSession.sessionToken),
            )
        }

        currentShowingPlayer = player
        lastShowingDeviceId = player.device.deviceId
    }

    /** For the buttons that other apps or a headset press, which aren't meant for a device. */
    fun dispatchMediaButton(event: KeyEvent?) {
        mediaSession?.controller?.dispatchMediaButtonEvent(event)
    }

    fun closeMediaNotification() {
        // Remove the notification
        context.getSystemService<NotificationManager>()
            ?.cancel(MPRIS_MEDIA_NOTIFICATION_ID)

        // Clear the current player and media session
        currentShowingPlayer = null
        synchronized(this) {
            mediaSession?.apply {
                setPlaybackState(PlaybackStateCompat.Builder().build())
                setMetadata(MediaMetadataCompat.Builder().build())
                isActive = false
                release()
            }
            mediaSession = null
            volumeProvider?.release()
            volumeProvider = null
        }
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences, key: String?) {
        updateMediaNotification()
    }

    fun playerSelected(player: MprisPlayer?) {
        currentShowingPlayer = player
        updateMediaNotification()
    }

    override fun onNotificationPosted(n: StatusBarNotification) {
        if (n.isSpotify()) {
            spotifyRunning = true
            updateMediaNotification()
        }
    }

    override fun onNotificationRemoved(n: StatusBarNotification) {
        if (n.isSpotify()) {
            spotifyRunning = false
            updateMediaNotification()
        }
    }

    override fun onListenerConnected(service: NotificationReceiver) {
        try {
            spotifyRunning = service.activeNotifications.any { n -> n.isSpotify() }
            updateMediaNotification()
        } catch (e: RuntimeException) {
            // getActiveNotifications can fail unexpectedly trying to unserialize Parcelables
            Log.w(TAG, "Failed to get active notifications", e)
        }
    }

    override fun onProviderStateChanged(systemVolumeProvider: SystemVolumeProvider, isActive: Boolean) {
        activeVolumeProvider = systemVolumeProvider.takeIf { isActive }
        mediaSession?.let(::configureRemotePlayback)
    }

    private fun configureRemotePlayback(mediaSession: MediaSessionCompat) {
        val prefs = DefaultPreferences.get(context)
        val allowVolumeKeys = prefs.getBoolean(context.getString(R.string.pref_mpris_volume_control_key), true)
        mediaSession.setPlaybackToRemote(activeVolumeProvider?.takeIf { allowVolumeKeys } ?: fixedVolumeProvider)
    }

    private fun StatusBarNotification.isSpotify(): Boolean =
        this.packageName == SPOTIFY_PACKAGE_NAME

    companion object {
        private const val TAG = "MprisMediaSession"

        private const val MPRIS_MEDIA_NOTIFICATION_ID =
            0x91b70463.toInt() // echo MprisNotification | md5sum | head -c 8
        private const val MPRIS_MEDIA_SESSION_TAG = "org.kde.kdeconnect_tp.media_session"

        private const val SPOTIFY_PACKAGE_NAME = "com.spotify.music"

        @delegate:SuppressLint("PrivateApi")
        private val isHyperOs: Boolean by lazy {
            runCatching {
                val getProperty = Class.forName("android.os.SystemProperties").getMethod("get", String::class.java)
                (getProperty.invoke(null, "ro.mi.os.version.name") as String).startsWith("OS")
            }.getOrDefault(false)
        }
    }
}
