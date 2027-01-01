/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class SavePickUseCase(private val catalogRepository: CatalogRepository) {
    /** Remembers what the user says that is playing with that title. */
    operator fun invoke(queryKey: String, pick: MediaPick) = catalogRepository.savePick(queryKey, pick)
}
