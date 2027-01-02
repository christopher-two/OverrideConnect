/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.repository

import android.content.Context
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeStatus
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawButtonCorner
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTool
import org.kde.kdeconnect.feature.remoteinput.domain.model.PenEvent
import org.kde.kdeconnect.feature.remoteinput.domain.repository.DrawingTabletRepository
import org.kde.kdeconnect.plugins.digitizer.DigitizerPlugin
import org.kde.kdeconnect.plugins.digitizer.DigitizerTool
import org.kde.kdeconnect.plugins.digitizer.ToolEvent

class DrawingTabletRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : DrawingTabletRepository {

    override fun observeTablet(deviceId: String): Flow<DrawingTablet?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        val hiddenKey = context.getString(R.string.digitizer_preference_key_hide_draw_button)
        val sideKey = context.getString(R.string.digitizer_preference_key_draw_button_side)
        return combine(
            plugin.device.observeStatus(),
            plugin.preferences.observeKeys(setOf(hiddenKey, sideKey)),
        ) { device, _ ->
            val isHidden = plugin.preferences.getBoolean(hiddenKey, false)
            DrawingTablet(
                device = device,
                drawButtonCorner = if (isHidden) null else cornerOf(plugin.preferences.getString(sideKey, null)),
            )
        }
    }

    private fun cornerOf(value: String?): DrawButtonCorner = when (value) {
        "top_left" -> DrawButtonCorner.TopStart
        "top_right" -> DrawButtonCorner.TopEnd
        "bottom_right" -> DrawButtonCorner.BottomEnd
        else -> DrawButtonCorner.BottomStart
    }

    override fun startSession(deviceId: String, width: Int, height: Int) {
        val metrics = context.resources.displayMetrics
        pluginOf(deviceId)?.startSession(
            width,
            height,
            (metrics.xdpi * MM_PER_INCH_INVERSE).roundToInt(),
            (metrics.ydpi * MM_PER_INCH_INVERSE).roundToInt(),
        )
    }

    override fun endSession(deviceId: String) {
        pluginOf(deviceId)?.endSession()
    }

    override fun draw(deviceId: String, event: PenEvent) {
        pluginOf(deviceId)?.reportEvent(
            ToolEvent(
                active = event.isActive,
                touching = event.isTouching,
                tool = event.tool?.let { if (it == DrawingTool.Pen) DigitizerTool.Pen else DigitizerTool.Rubber },
                x = event.x,
                y = event.y,
                pressure = event.pressure,
            )
        )
    }

    private fun pluginOf(deviceId: String): DigitizerPlugin? = deviceRepository.getPlugin(deviceId)

    private companion object {
        /** The protocol wants the resolution in dots per millimeter. */
        const val MM_PER_INCH_INVERSE = 0.0393701
    }
}
