/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class FindCatalogColorUseCase(private val catalogRepository: CatalogRepository) {
    /** The color that stands for a picture, as ARGB. */
    suspend operator fun invoke(picture: CatalogPicture): Int? = catalogRepository.findColor(picture)
}
