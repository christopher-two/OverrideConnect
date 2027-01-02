/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeStatus
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.feature.remoteinput.data.mapper.toNetworkPacket
import org.kde.kdeconnect.feature.remoteinput.data.mapper.toTouchpadSettings
import org.kde.kdeconnect.feature.remoteinput.data.mapper.touchpadPreferenceKeys
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteKey
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TvRemote
import org.kde.kdeconnect.feature.remoteinput.domain.repository.RemoteInputRepository
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin

class RemoteInputRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : RemoteInputRepository {

    override fun observeTouchpad(deviceId: String): Flow<Touchpad?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        return combine(
            plugin.device.observeStatus(),
            plugin.isKeyboardEnabledFlow,
            plugin.preferences.observeKeys(touchpadPreferenceKeys(context)),
        ) { device, isKeyboardSupported, _ ->
            Touchpad(
                device = device,
                isKeyboardSupported = isKeyboardSupported,
                settings = plugin.preferences.toTouchpadSettings(context),
            )
        }
    }

    override fun observeTvRemote(deviceId: String): Flow<TvRemote?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        val homeKey = context.getString(R.string.pref_bigscreen_show_home)
        val backKey = context.getString(R.string.pref_bigscreen_show_back)
        val closeKey = context.getString(R.string.pref_bigscreen_show_close)
        return combine(
            plugin.device.observeStatus(),
            plugin.preferences.observeKeys(setOf(homeKey, backKey, closeKey)),
        ) { device, _ ->
            TvRemote(
                device = device,
                showsHome = plugin.preferences.getBoolean(homeKey, true),
                showsBack = plugin.preferences.getBoolean(backKey, true),
                showsClose = plugin.preferences.getBoolean(closeKey, true),
            )
        }
    }

    override fun send(deviceId: String, input: RemoteInput) {
        val plugin = pluginOf(deviceId) ?: return
        when (input) {
            is RemoteInput.Move -> plugin.sendMouseDelta(input.dx, input.dy)
            is RemoteInput.Scroll -> plugin.sendScroll(input.dx, input.dy)
            is RemoteInput.Click -> plugin.click(input.button)
            RemoteInput.DoubleClick -> plugin.sendDoubleClick()
            RemoteInput.Hold -> plugin.sendSingleHold()
            RemoteInput.Release -> plugin.sendSingleRelease()
            is RemoteInput.Press -> plugin.press(input.key)
            is RemoteInput.TypeKey -> input.stroke.toNetworkPacket()?.let(plugin::sendPacket)
            is RemoteInput.TypeText -> plugin.sendText(input.text)
        }
    }

    private fun MousePadPlugin.click(button: MouseButton) = when (button) {
        MouseButton.Left -> sendLeftClick()
        MouseButton.Middle -> sendMiddleClick()
        MouseButton.Right -> sendRightClick()
    }

    private fun MousePadPlugin.press(key: RemoteKey) = when (key) {
        RemoteKey.Left -> sendLeft()
        RemoteKey.Right -> sendRight()
        RemoteKey.Up -> sendUp()
        RemoteKey.Down -> sendDown()
        RemoteKey.Select -> sendSelect()
        RemoteKey.Home -> sendHome()
        RemoteKey.Back -> sendBack()
        RemoteKey.Close -> sendClose()
        RemoteKey.ShowDesktop -> sendShowDesktop()
        RemoteKey.PreviousWorkspace -> sendWorkspaceLeft()
        RemoteKey.NextWorkspace -> sendWorkspaceRight()
    }

    private fun pluginOf(deviceId: String): MousePadPlugin? = deviceRepository.getPlugin(deviceId)
}
