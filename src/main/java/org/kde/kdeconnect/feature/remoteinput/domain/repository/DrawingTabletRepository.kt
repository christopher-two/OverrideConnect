/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.domain.model.PenEvent

interface DrawingTabletRepository {

    /** Emits null if the device is gone or can't be drawn on. */
    fun observeTablet(deviceId: String): Flow<DrawingTablet?>

    // Packets are only queued here, so none of these wait

    /** @param width in pixels, like [height] */
    fun startSession(deviceId: String, width: Int, height: Int)

    fun endSession(deviceId: String)

    fun draw(deviceId: String, event: PenEvent)
}
