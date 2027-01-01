/*
 * SPDX-FileCopyrightText: 2026 Youssef Al-Bor3y <youssefelbor3y@protonmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.inputdevicesreceiver

import android.hardware.display.DisplayManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import androidx.annotation.RequiresApi
import androidx.core.content.getSystemService
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.plugins.mousereceiver.MouseReceiverPlugin
import org.kde.kdeconnect_tp.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@LoadablePlugin
class InputDevicesReceiverPlugin : Plugin(), KoinComponent {
    private val sharedCursor: SharedCursor by inject()

    // Depends on MouseReceiverPlugin, which requires API 24
    override val minSdk: Int = Build.VERSION_CODES.N

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_inputdevicesreceiver)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_inputdevicesreceiver_desc)

    private val metrics = DisplayMetrics()
    private lateinit var displayManager: DisplayManager
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {}
        override fun onDisplayRemoved(displayId: Int) {}
        override fun onDisplayChanged(displayId: Int) { resolveDisplaySize() }
    }

    override fun onCreate() {
        // We need to listen to display rotation changes, otherwise unintended behavior will happen
        // if the display rotates while we have the cursor.
        displayManager = context.getSystemService<DisplayManager>()!!
        resolveDisplaySize()
        displayManager.registerDisplayListener(displayListener, null)
    }

    override fun onDestroy() {
        displayManager.unregisterDisplayListener(displayListener)
    }

    private fun resolveDisplaySize() {
        @Suppress("DEPRECATION")
        displayManager.getDisplay(Display.DEFAULT_DISPLAY)
            .getRealMetrics(metrics)
    }

    private fun release(dx: Int, dy: Int) {
        val np = NetworkPacket(PACKET_TYPE_SHAREINPUTDEVICES)

        np["releaseDeltax"] = dx
        np["releaseDeltay"] = dy

        device.sendPacket(np)
        sharedCursor.enterEdge = SharedCursor.NO_EDGE
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    override fun onPacketReceived(np: NetworkPacket): Boolean {
        val mouseReceiverPlugin = device.getPlugin<MouseReceiverPlugin>()

        // If we do not have the permission or the MouseReceiverPlugin is disabled (either from the beginning or the user disabled it while the cursor was in our possession),
        // we must hand over control to the other end.
        if (mouseReceiverPlugin == null) {
            sharedCursor.x = np.getInt("deltax", sharedCursor.x)
            sharedCursor.y = np.getInt("deltay", sharedCursor.y)

            release(sharedCursor.x, sharedCursor.y)
            return false
        }

        if (np.type == PACKET_TYPE_SHAREINPUTDEVICES_REQUEST) {
            sharedCursor.enterEdge = np.getInt("exitEdge")
            val dx = np.getInt("deltax")
            val dy = np.getInt("deltay")

            val packet = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)

            when (sharedCursor.enterEdge) {
                TOP_EDGE -> {
                    packet["x"] = dx
                    packet["y"] = 1
                }
                LEFT_EDGE -> {
                    packet["x"] = 1
                    packet["y"] = dy
                }
                RIGHT_EDGE -> {
                    packet["x"] = metrics.widthPixels - 1
                    packet["y"] = dy
                }
                BOTTOM_EDGE -> {
                    packet["x"] = dx
                    packet["y"] = metrics.heightPixels - 1
                }
            }
            mouseReceiverPlugin.onPacketReceived(packet)
        } else if (np.type == PACKET_TYPE_MOUSEPAD_REQUEST && np.has("dx") && sharedCursor.enterEdge != SharedCursor.NO_EDGE) {
            when (sharedCursor.enterEdge) {
                TOP_EDGE -> if (sharedCursor.y == 0) release(sharedCursor.x, 0)
                LEFT_EDGE -> if (sharedCursor.x == 0) release(0, sharedCursor.y)
                RIGHT_EDGE -> if (sharedCursor.x == metrics.widthPixels) release(0, sharedCursor.y)
                BOTTOM_EDGE -> if (sharedCursor.y == metrics.heightPixels) release(sharedCursor.x, 0)
            }
        }
        return true
    }

    override val supportedPacketTypes: Array<String> = arrayOf(PACKET_TYPE_MOUSEPAD_REQUEST, PACKET_TYPE_SHAREINPUTDEVICES_REQUEST)
    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_SHAREINPUTDEVICES)

    companion object {
        // Those are Qt edges but inverted, so TOP_EDGE is actually Qt::BottomEdge.
        private const val TOP_EDGE = 0x00008
        private const val LEFT_EDGE = 0x00004
        private const val RIGHT_EDGE = 0x00002
        private const val BOTTOM_EDGE = 0x00001

        private const val PACKET_TYPE_MOUSEPAD_REQUEST = "kdeconnect.mousepad.request"
        private const val PACKET_TYPE_SHAREINPUTDEVICES = "kdeconnect.shareinputdevices"
        private const val PACKET_TYPE_SHAREINPUTDEVICES_REQUEST = "kdeconnect.shareinputdevices.request"
    }
}
