/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.support.v4.media.session.MediaSessionCompat
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.common.notifications.NotificationChannelIds
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.plugins.AppScreens
import org.kde.kdeconnect.plugins.R

/** Builds the notification that shows what is playing, with the buttons to control it. */
class MprisNotificationFactory(
    private val context: Context,
    private val appScreens: AppScreens,
) {

    fun create(player: MprisPlayer, cover: Bitmap?, sessionToken: MediaSessionCompat.Token): Notification {
        val actions = actionsOf(player)
        // So it feels like other media players
        val style = MediaStyle()
            .setMediaSession(sessionToken)
            .setShowActionsInCompactView(*IntArray(actions.size.coerceAtMost(MAX_COMPACT_ACTIONS)) { it })
        val builder = NotificationCompat.Builder(context, NotificationChannelIds.MEDIA_CONTROL)
            .setAutoCancel(false)
            .setContentIntent(openPlayerIntent(player))
            .setSmallIcon(R.drawable.ic_play_white)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSubText(player.device.name)
            .setContentTitle(player.title)
            .setContentText(describe(player))
            .setLargeIcon(cover)
            // Only one that is paused can be dismissed
            .setOngoing(player.isPlaying)
            .setGroup(GROUP)
            .setStyle(style)
        if (!player.isPlaying) {
            builder.setDeleteIntent(
                broadcastIntent(player, MprisMediaNotificationReceiver.ACTION_CLOSE_NOTIFICATION)
            )
        }
        actions.forEach(builder::addAction)
        return builder.build()
    }

    private fun describe(player: MprisPlayer): String {
        val song = listOf(player.artist, player.album).filter(String::isNotEmpty).joinToString(" - ")
        return if (song.isEmpty()) player.playerName else "$song (${player.playerName})"
    }

    private fun actionsOf(player: MprisPlayer): List<NotificationCompat.Action> = buildList {
        if (player.isGoPreviousAllowed) {
            add(
                action(
                    player,
                    R.drawable.ic_previous_white,
                    UiR.string.mpris_previous,
                    MprisMediaNotificationReceiver.ACTION_PREVIOUS,
                )
            )
        }
        if (player.isPlaying && player.isPauseAllowed) {
            add(
                action(
                    player,
                    R.drawable.ic_pause_white,
                    UiR.string.mpris_pause,
                    MprisMediaNotificationReceiver.ACTION_PAUSE,
                )
            )
        }
        if (!player.isPlaying && player.isPlayAllowed) {
            add(
                action(player, R.drawable.ic_play_white, UiR.string.mpris_play, MprisMediaNotificationReceiver.ACTION_PLAY)
            )
        }
        if (player.isGoNextAllowed) {
            add(
                action(player, R.drawable.ic_next_white, UiR.string.mpris_next, MprisMediaNotificationReceiver.ACTION_NEXT)
            )
        }
    }

    private fun action(
        player: MprisPlayer,
        @DrawableRes icon: Int,
        @StringRes title: Int,
        name: String,
    ): NotificationCompat.Action =
        NotificationCompat.Action.Builder(icon, context.getString(title), broadcastIntent(player, name)).build()

    private fun broadcastIntent(player: MprisPlayer, action: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, MprisMediaNotificationReceiver::class.java)
            .setAction(action)
            .putExtra(MprisMediaNotificationReceiver.EXTRA_DEVICE_ID, player.device.deviceId)
            .putExtra(MprisMediaNotificationReceiver.EXTRA_MPRIS_PLAYER, player.playerName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun openPlayerIntent(player: MprisPlayer): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        appScreens.tool(player.device.deviceId, ToolScreen.Player, player.playerName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        const val GROUP = "MprisMediaSession"
        const val MAX_COMPACT_ACTIONS = 3
    }
}
