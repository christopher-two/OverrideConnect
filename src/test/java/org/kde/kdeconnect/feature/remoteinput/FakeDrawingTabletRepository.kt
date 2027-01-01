/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.domain.model.PenEvent
import org.kde.kdeconnect.feature.remoteinput.domain.repository.DrawingTabletRepository

class FakeDrawingTabletRepository(tablet: DrawingTablet?) : DrawingTabletRepository {

    val tablet = MutableStateFlow(tablet)
    val calls = mutableListOf<String>()

    override fun observeTablet(deviceId: String): Flow<DrawingTablet?> = tablet

    override fun startSession(deviceId: String, width: Int, height: Int) {
        calls += "start $width x $height"
    }

    override fun endSession(deviceId: String) {
        calls += "end"
    }

    override fun draw(deviceId: String, event: PenEvent) {
        calls += "draw"
    }
}
