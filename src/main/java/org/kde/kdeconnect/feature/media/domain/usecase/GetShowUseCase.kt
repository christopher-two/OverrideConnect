/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.model.Show
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class GetShowUseCase(private val catalogRepository: CatalogRepository) {
    /** Null if the service can't be reached. */
    suspend operator fun invoke(id: Int): Show? = catalogRepository.getShow(id)
}
