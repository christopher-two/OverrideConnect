/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.content.LocusIdCompat
import androidx.core.content.getSystemService
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.navigation.AppScreens
import org.kde.kdeconnect.plugins.share.FilePacketReader.uriToNetworkPacket
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect_tp.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * A Plugin for sharing and receiving files and uris.
 *
 *
 * All of the associated I/O work runs on background threads, see [ShareJob].
 *
 */
@LoadablePlugin
class SharePlugin : Plugin(), KoinComponent {
    private val appScreens: AppScreens by inject()
    private val backgroundActivityStarter: BackgroundActivityStarter by inject()

    private val handler: Handler = Handler(Looper.getMainLooper())
    private var receiveFileJob: CompositeReceiveFileJob? = null
    private var uploadFileJob: CompositeUploadFileJob? = null
    private val pendingUrls: PendingUrls by lazy { PendingUrls(context) }

    override fun onCreate() {
        createOrUpdateDynamicShortcut()
        // Deliver URLs previously shared to this device now that it's connected
        deliverPreviouslySentIntents()
    }

    override fun onDestroy() {
        for (shortcut in ShortcutManagerCompat.getDynamicShortcuts(context)) {
            if (shortcut.id != device.deviceId) continue
            if (!device.isReachable && shortcut.isPinned && device.isPluginEnabled(pluginKey)) {
                // Create an updated shortcut with the same ID
                createOrUpdateDynamicShortcut(shortcut)
                break
            } else {
                ShortcutManagerCompat.removeLongLivedShortcuts(context,listOf(shortcut.id))
            }
        }
    }

    private fun createOrUpdateDynamicShortcut(shortcutToUpdate: ShortcutInfoCompat? = null) {
        val icon = IconCompat.createWithResource(
            context, device.deviceType.toShortcutDrawableId()
        )
        val shortcutIntent: Intent = shortcutToUpdate?.intent
            ?: appScreens.device(device.deviceId).setAction(Intent.ACTION_VIEW)
        val shortcut = ShortcutInfoCompat.Builder(context, device.deviceId)
            .setIntent(shortcutIntent)
            .setIcon(icon)
            .setShortLabel(
                if (shortcutToUpdate == null) {
                    device.name
                } else {
                    context.getString(
                        R.string.unreachable_device_dynamic_shortcut,
                        shortcutToUpdate.shortLabel
                    )
                }
            )
            .setCategories(
                if (shortcutToUpdate == null) {
                    setOf("org.kde.kdeconnect.category.SHARE_TARGET")
                } else {
                    shortcutToUpdate.categories ?: emptySet()
                }
            )
            .setLocusId(
                if (shortcutToUpdate == null)
                    LocusIdCompat(device.deviceId)
                else
                    shortcutToUpdate.locusId
            )
            .build()
        if (shortcutToUpdate == null) {
            ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
        } else {
            ShortcutManagerCompat.updateShortcuts(context, listOf(shortcut))
        }
    }

    private fun deliverPreviouslySentIntents() = sendUrls(pendingUrls.take(device.deviceId))

    override val optionalPermissionExplanation: Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            R.string.share_notifications_explanation
        } else {
            R.string.share_optional_permission_explanation
        }

    override val displayName: String
        get() = context.resources
            .getString(R.string.pref_plugin_sharereceiver)

    override val description: String
        get() = context.resources
            .getString(R.string.pref_plugin_sharereceiver_desc)

    override fun getUiButtons(): List<PluginUiButton> = listOf(
        PluginUiButton(
            context.getString(R.string.send_files),
            PluginToolTarget.Screen(ToolScreen.SendFiles),
        )
    )

    override val hasSettings: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        try {
            if (np.type == PACKET_TYPE_SHARE_REQUEST_UPDATE) {
                receiveFileJob
                    ?.takeIf { it.isRunning }
                    ?.updateTotals(np.getInt(KEY_NUMBER_OF_FILES), np.getLong(KEY_TOTAL_PAYLOAD_SIZE))
                return true
            }
            if (np.has("filename")) {
                receiveFile(np)
            } else if (np.has("text")) {
                receiveText(np)
            } else if (np.has("url")) {
                receiveUrl(np)
            } else {
                Log.e(TAG, "Error: Nothing attached!")
            }
        } catch (e: Exception) {
            // Whatever a device sends must not stop the app
            Log.e(TAG, "Could not receive what was shared", e)
        }
        return true
    }

    private fun receiveUrl(np: NetworkPacket) {
        val url = np.getString("url")
        Log.i(TAG, "hasUrl: $url")
        val browserIntent = Intent(Intent.ACTION_VIEW, url.toUri())
        browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        backgroundActivityStarter.start(browserIntent, url)
    }

    private fun receiveText(np: NetworkPacket) {
        val cm = context.getSystemService<ClipboardManager>()!!
        val text = np.getString("text")
        cm.setPrimaryClip(ClipData.newPlainText(null, text))
        handler.post {
            Toast.makeText(context, R.string.shareplugin_text_saved, Toast.LENGTH_LONG).show()
        }
    }

    private fun receiveFile(np: NetworkPacket) {
        val hasNumberOfFiles = np.has(KEY_NUMBER_OF_FILES)
        val isOpen = np.getBoolean("open", false)
        // Only one batch receive job (`receiveFileJob`) runs at a time, and all new files are added to it
        // The exceptions are packets from older clients that don't set KEY_NUMBER_OF_FILES, or packets with `open` set to true
        val canAddToBatch = hasNumberOfFiles && !isOpen

        if (!hasNumberOfFiles) {
            np[KEY_NUMBER_OF_FILES] = 1
            np[KEY_TOTAL_PAYLOAD_SIZE] = np.payloadSize
        }

        // If there's an existing batch, try adding the packet to it
        if (canAddToBatch && receiveFileJob?.addNetworkPacket(np) == true) {
            // If the current job can accept the packets, we are done
            return
        }

        val job = CompositeReceiveFileJob(device, ::jobDone)
        job.addNetworkPacket(np)
        if (canAddToBatch) {
            receiveFileJob = job
        }
        job.start()
    }

    fun sendUrls(urls: List<String>) {
        for (url in urls) {
            val np = NetworkPacket(PACKET_TYPE_SHARE_REQUEST)
            np["url"] = url
            device.sendPacket(np)
        }
    }

    fun sendText(text: String) {
        val np = NetworkPacket(PACKET_TYPE_SHARE_REQUEST)
        np["text"] = text
        device.sendPacket(np)
    }

    /** Returns once the files have been opened. They are sent afterwards. */
    fun sendFiles(uriList: List<Uri>) {
        //Read all the data early, as we only have permissions to do it while the activity is alive
        val packets = uriList.mapNotNull { uriToNetworkPacket(context, it, PACKET_TYPE_SHARE_REQUEST) }
        if (packets.isEmpty()) return

        // If there's an existing batch, try adding the packets to it
        if (uploadFileJob?.addNetworkPackets(packets) == true) return

        val job = CompositeUploadFileJob(device, ::jobDone)
        job.addNetworkPackets(packets)
        uploadFileJob = job
        job.start()
    }

    override val supportedPacketTypes= arrayOf(
        PACKET_TYPE_SHARE_REQUEST,
        PACKET_TYPE_SHARE_REQUEST_UPDATE
    )

    override val outgoingPacketTypes = arrayOf(PACKET_TYPE_SHARE_REQUEST)

    override val optionalPermissions =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.POST_NOTIFICATIONS)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            emptyArray()
        } else {
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

    private fun jobDone(job: ShareJob) {
        if (job === receiveFileJob) {
            receiveFileJob = null
        } else if (job === uploadFileJob) {
            uploadFileJob = null
        }
    }

    override fun onDeviceUnpaired(context: Context, deviceId: String) {
        Log.i(TAG, "onDeviceUnpaired deviceId = $deviceId")
        PendingUrls(context).remove(deviceId)
    }

    companion object {
        private const val TAG : String = "SharePlugin"

        internal const val ACTION_CANCEL_SHARE: String = "org.kde.kdeconnect.plugins.share.CancelShare"
        internal const val CANCEL_SHARE_BACKGROUND_JOB_ID_EXTRA: String = "backgroundJobId"

        private const val PACKET_TYPE_SHARE_REQUEST = "kdeconnect.share.request"
        internal const val PACKET_TYPE_SHARE_REQUEST_UPDATE: String = "kdeconnect.share.request.update"

        internal const val KEY_NUMBER_OF_FILES: String = "numberOfFiles"
        internal const val KEY_TOTAL_PAYLOAD_SIZE: String = "totalPayloadSize"
    }
}
