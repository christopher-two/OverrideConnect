/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey

interface PresenterRepository {

    /** Emits null if the device is gone or can't show slides. */
    fun observePresentation(deviceId: String): Flow<Presentation?>

    // Packets are only queued here, so none of these wait

    fun press(deviceId: String, key: PresenterKey)

    fun movePointer(deviceId: String, dx: Float, dy: Float)

    fun hidePointer(deviceId: String)
}
