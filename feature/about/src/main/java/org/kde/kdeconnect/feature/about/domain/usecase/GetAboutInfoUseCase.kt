/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.domain.usecase

import org.kde.kdeconnect.feature.about.domain.model.AboutInfo
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository

class GetAboutInfoUseCase(private val aboutRepository: AboutRepository) {
    operator fun invoke(): AboutInfo = aboutRepository.getAboutInfo()
}
