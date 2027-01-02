/*
 * SPDX-FileCopyrightText: 2014 Ahmed I. Khalil <ahmedibrahimkhali@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.plugins.R

@LoadablePlugin
class MousePadPlugin : Plugin() {

    val isKeyboardEnabledFlow: StateFlow<Boolean>
        field = MutableStateFlow(true)

    /** Whether the other device takes text, and not only the mouse. */
    val isKeyboardEnabled: Boolean
        get() = isKeyboardEnabledFlow.value

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        isKeyboardEnabledFlow.value = np.getBoolean("state", true)
        return true
    }

    override val displayName: String
        get() = context.getString(UiR.string.pref_plugin_mousepad)

    override fun getUiButtons(): List<PluginUiButton> {
        val mouseAndKeyboardInput = PluginUiButton(
            context.getString(R.string.open_mousepad),
            PluginToolTarget.Screen(ToolScreen.RemoteInput),
        )
        if (device.deviceType != DeviceType.TV) return listOf(mouseAndKeyboardInput)
        val tvInput = PluginUiButton(
            context.getString(R.string.open_mousepad_tv),
            PluginToolTarget.Screen(ToolScreen.Bigscreen),
        )
        val isMouseHidden = preferences.getBoolean(context.getString(R.string.pref_bigscreen_hide_mouse_input), false)
        return if (isMouseHidden) listOf(tvInput) else listOf(mouseAndKeyboardInput, tvInput)
    }

    override val description: String
        get() = context.getString(R.string.pref_plugin_mousepad_desc_nontv)

    override val hasSettings: Boolean = true

    override val keepAliveWhenUnreachable: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE


    fun sendMouseDelta(dx: Float, dy: Float) {
        if (!device.isReachable) return // Called continuously while moving, don't spam failures
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["dx"] = dx.toDouble()
        np["dy"] = dy.toDouble()
        sendPacket(np)
    }

    fun sendLeftClick() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["singleclick"] = true
        sendPacket(np)
    }

    fun sendDoubleClick() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["doubleclick"] = true
        sendPacket(np)
    }

    fun sendMiddleClick() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["middleclick"] = true
        sendPacket(np)
    }

    fun sendRightClick() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["rightclick"] = true
        sendPacket(np)
    }

    fun sendSingleHold() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["singlehold"] = true
        sendPacket(np)
    }

    fun sendSingleRelease() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["singlerelease"] = true
        sendPacket(np)
    }

    fun sendScroll(dx: Double, dy: Double) {
        if (!device.isReachable) return // Called continuously while scrolling, don't spam failures
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["scroll"] = true
        np["dx"] = dx
        np["dy"] = dy
        sendPacket(np)
    }

    fun sendLeft() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_DPAD_LEFT)
        sendPacket(np)
    }

    fun sendRight() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_DPAD_RIGHT)
        sendPacket(np)
    }

    fun sendUp() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_DPAD_UP)
        sendPacket(np)
    }

    fun sendDown() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_DPAD_DOWN)
        sendPacket(np)
    }

    fun sendSelect() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_ENTER)
        sendPacket(np)
    }

    fun sendHome() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["super"] = true // HACK to make it work on devices that don't support super as a special key
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_META_LEFT)
        device.sendPacket(np)
    }

    fun sendShowDesktop() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["super"] = true
        np["key"] = "d"
        sendPacket(np)
    }

    fun sendWorkspaceLeft() = sendSuperShortcut(KeyEvent.KEYCODE_PAGE_UP)

    fun sendWorkspaceRight() = sendSuperShortcut(KeyEvent.KEYCODE_PAGE_DOWN)

    private fun sendSuperShortcut(keyCode: Int) {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["super"] = true
        np["specialKey"] = SpecialKeys.requireCodeOf(keyCode)
        sendPacket(np)
    }

    fun sendBack() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_ESCAPE)
        device.sendPacket(np)
    }

    fun sendClose() {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["alt"] = true
        np["specialKey"] = SpecialKeys.requireCodeOf(KeyEvent.KEYCODE_F4)
        device.sendPacket(np)
    }

    fun sendText(content: String) {
        val np = NetworkPacket(PACKET_TYPE_MOUSEPAD_REQUEST)
        np["key"] = content
        sendPacket(np)
    }

    fun sendPacket(np: NetworkPacket) {
        device.sendPacket(np)
    }

    override val supportedPacketTypes = arrayOf(PACKET_TYPE_MOUSEPAD_KEYBOARDSTATE)
    override val outgoingPacketTypes = arrayOf(PACKET_TYPE_MOUSEPAD_REQUEST)

    companion object {
        const val PACKET_TYPE_MOUSEPAD_REQUEST: String = "kdeconnect.mousepad.request"
        private const val PACKET_TYPE_MOUSEPAD_KEYBOARDSTATE = "kdeconnect.mousepad.keyboardstate"
    }
}
