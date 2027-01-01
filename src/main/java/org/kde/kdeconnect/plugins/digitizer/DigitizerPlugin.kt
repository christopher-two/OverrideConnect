/*
 * SPDX-FileCopyrightText: 2025 Martin Sh <hemisputnik@proton.me>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.digitizer

import android.util.Log
import org.kde.kdeconnect.core.device.LocalDeviceType
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect_tp.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@LoadablePlugin
class DigitizerPlugin : Plugin(), KoinComponent {
    private val localDeviceType: LocalDeviceType by inject()

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_digitizer)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_digitizer_desc)

    override val isEnabledByDefault: Boolean
        get() = localDeviceType.isTablet

    override fun getUiButtons(): List<PluginUiButton> = listOf(
        PluginUiButton(
            context.getString(R.string.use_digitizer),
            PluginToolTarget.Screen(ToolScreen.Digitizer),
        )
    )

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        Log.e(TAG, "The drawing tablet plugin should not be able to receive any packets!")
        return false
    }

    private data class Session(val width: Int, val height: Int, val resolutionX: Int, val resolutionY: Int)

    // Kept across reconnections, so the session can be restarted
    private var session: Session? = null

    override fun onCreate() {
        session?.let(::sendStartSession)
    }

    fun startSession(width: Int, height: Int, resolutionX: Int, resolutionY: Int) {
        val session = Session(width, height, resolutionX, resolutionY)
        this.session = session
        sendStartSession(session)
    }

    private fun sendStartSession(session: Session) {
        val np = NetworkPacket(PACKET_TYPE_DIGITIZER_SESSION).apply {
            set("action", "start")
            set("width", session.width)
            set("height", session.height)
            set("resolutionX", session.resolutionX)
            set("resolutionY", session.resolutionY)
        }
        device.sendPacket(np)
    }

    fun endSession() {
        session = null
        val np = NetworkPacket(PACKET_TYPE_DIGITIZER_SESSION).apply {
            set("action", "end")
        }
        device.sendPacket(np)
    }

    fun reportEvent(event: ToolEvent) {
        if (!device.isReachable) return // Called continuously while drawing, don't spam failures
        Log.d(TAG, "reportEvent: $event")

        val np = NetworkPacket(PACKET_TYPE_DIGITIZER).also { packet ->
            event.active?.let { packet["active"] = it }
            event.touching?.let { packet["touching"] = it }
            event.tool?.let { packet["tool"] = it.name }
            event.x?.let { packet["x"] = it }
            event.y?.let { packet["y"] = it }
            event.pressure?.let { packet["pressure"] = it }
        }
        device.sendPacket(np)
    }

    override val hasSettings: Boolean = true

    override val keepAliveWhenUnreachable: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE


    override val supportedPacketTypes: Array<String>
        get() = arrayOf()

    override val outgoingPacketTypes: Array<String>
        get() = arrayOf(
            PACKET_TYPE_DIGITIZER_SESSION,
            PACKET_TYPE_DIGITIZER,
        )

    companion object {
        private const val PACKET_TYPE_DIGITIZER_SESSION = "kdeconnect.digitizer.session"
        private const val PACKET_TYPE_DIGITIZER = "kdeconnect.digitizer"

        private const val TAG = "DigitizerPlugin"
    }
}
