/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.usecase

import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository

class PressPresenterKeyUseCase(private val presenterRepository: PresenterRepository) {
    operator fun invoke(deviceId: String, key: PresenterKey) = presenterRepository.press(deviceId, key)
}
