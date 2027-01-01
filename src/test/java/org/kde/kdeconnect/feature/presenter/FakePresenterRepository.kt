/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository

class FakePresenterRepository(presentation: Presentation?) : PresenterRepository {

    val presentation = MutableStateFlow(presentation)
    val pressed = mutableListOf<PresenterKey>()
    val moves = mutableListOf<Pair<Float, Float>>()
    var timesHidden = 0

    override fun observePresentation(deviceId: String): Flow<Presentation?> = presentation

    override fun press(deviceId: String, key: PresenterKey) {
        pressed += key
    }

    override fun movePointer(deviceId: String, dx: Float, dy: Float) {
        moves += dx to dy
    }

    override fun hidePointer(deviceId: String) {
        timesHidden++
    }
}
