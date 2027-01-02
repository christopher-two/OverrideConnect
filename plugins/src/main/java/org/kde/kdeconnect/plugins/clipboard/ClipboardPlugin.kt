/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.clipboard

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.PluginUiMenuEntry
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.plugins.R

@LoadablePlugin
class ClipboardPlugin(
    lazyClipboardListener: Lazy<ClipboardListener>,
) : Plugin() {

    /** It starts to listen once a device needs it. */
    private val clipboardListener: ClipboardListener by lazyClipboardListener

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_clipboard)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_clipboard_desc)

    override val hasSettings: Boolean = true

    override val settingsScope = SettingsScope.PER_DEVICE


    override fun onPacketReceived(np: NetworkPacket): Boolean {
        val content = np.getString("content")
        when (np.type) {
            (PACKET_TYPE_CLIPBOARD) -> {
                clipboardListener.setText(content)
                return true
            }
            (PACKET_TYPE_CLIPBOARD_CONNECT) -> {
                val packetTime = np.getLong("timestamp")
                // If the packetTime is 0, it means the timestamp is unknown (so do nothing).
                if (packetTime == 0L) {
                    return false
                }
                val localTime = localClipboardTimestamp()
                if (localTime == null || packetTime < localTime) {
                    return false
                }
                if ("content" in np) { // change clipboard if content is in NetworkPacket
                    clipboardListener.setText(content)
                }
                return true
            }
            else -> throw UnsupportedOperationException("Unknown packet type: ${np.type}")
        }
    }

    /**
     * When the clipboard of the phone last changed, in epoch milliseconds. Null if it can't be known, as when the
     * app can't watch it in the background nor read it for lack of focus: then it mustn't be overwritten.
     */
    private fun localClipboardTimestamp(): Long? {
        val systemTimestamp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService<ClipboardManager>()?.primaryClipDescription?.timestamp ?: 0L
        } else {
            0L
        }
        // Without automatic sync, the listener misses what is copied in other apps, so its timestamp may be stale
        if (!canSyncAutomatically(context) && systemTimestamp <= 0L) return null
        return maxOf(clipboardListener.updateTimestamp, systemTimestamp)
    }

    private val observer: ClipboardObserver = object : ClipboardObserver {
        override fun clipboardChanged(content: String, contentType: ClipboardContentType) {
            if (!isSkipped(contentType)) propagateClipboard(content)
        }
    }

    private fun isSkipped(contentType: ClipboardContentType): Boolean =
        contentType == ClipboardContentType.Password &&
            preferences.getBoolean(context.getString(R.string.clipboard_preference_key_skip_sensitive), false)

    @VisibleForTesting
    fun propagateClipboard(content: String) {
        val np = NetworkPacket(PACKET_TYPE_CLIPBOARD)
        np["content"] = content
        device.sendPacket(np)
    }

    private fun sendConnectPacket() {
        val content = clipboardListener.currentContent ?: return // Send clipboard only if it had been initialized
        if (isSkipped(clipboardListener.currentContentType)) return
        val np = NetworkPacket(PACKET_TYPE_CLIPBOARD_CONNECT)
        val timestamp = clipboardListener.updateTimestamp
        np["timestamp"] = timestamp
        np["content"] = content
        device.sendPacket(np)
    }


    override fun onCreate() {
        clipboardListener.registerObserver(observer)
        sendConnectPacket()
    }

    override fun onDestroy() {
        clipboardListener.removeObserver(observer)
    }

    override val supportedPacketTypes: Array<String> = arrayOf(PACKET_TYPE_CLIPBOARD, PACKET_TYPE_CLIPBOARD_CONNECT)

    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_CLIPBOARD, PACKET_TYPE_CLIPBOARD_CONNECT)

    private val sendClipboard = PluginToolTarget.Action(::userInitiatedSendClipboard)

    override fun getUiButtons(): List<PluginUiButton> {
        return if (!canSyncAutomatically(context)) {
            listOf(PluginUiButton(context.getString(R.string.send_clipboard), sendClipboard))
        } else {
            emptyList()
        }
    }

    override fun getUiMenuEntries(): List<PluginUiMenuEntry> {
        return if (canSyncAutomatically(context)) {
            // If automatic sync is supported, add the manual action less prominently, as a menu entry instead of a button.
            listOf(PluginUiMenuEntry(context.getString(R.string.send_clipboard), sendClipboard))
        } else {
            emptyList()
        }
    }

    private fun userInitiatedSendClipboard() {
        if (isDeviceInitialized) {
            val clipboardManager = context.getSystemService<ClipboardManager>()!!
            val item: ClipData.Item
            if (clipboardManager.hasPrimaryClip()) {
                item = clipboardManager.primaryClip!!.getItemAt(0)
                val content = item.coerceToText(this.context).toString()
                // Don't check if the content is sensitive, just send it
                this.propagateClipboard(content)
                Toast.makeText(this.context, R.string.pref_plugin_clipboard_sent, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        /**
         * Packet containing just clipboard contents, sent when a device updates its clipboard.
         *
         *
         * The body should look like so:
         * {
         * "content": "password"
         * }
         */
        private const val PACKET_TYPE_CLIPBOARD = "kdeconnect.clipboard"

        /**
         * Packet containing clipboard contents and a timestamp that the contents were last updated, sent
         * on first connection
         *
         *
         * The timestamp is milliseconds since epoch. It can be 0, which indicates that the clipboard
         * update time is currently unknown.
         *
         *
         * The body should look like so:
         * {
         * "timestamp": 542904563213,
         * "content": "password"
         * }
         */
        private const val PACKET_TYPE_CLIPBOARD_CONNECT = "kdeconnect.clipboard.connect"

        fun canSyncAutomatically(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                return true
            }
            // Check if hack to read clipboard changes from logs is enabled
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED
        }

    }
}
