/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.picture.SeedColorFinder

class FindCoverColorUseCase(private val seedColorFinder: SeedColorFinder) {

    /** The color that is already known, as ARGB. */
    fun known(coverUrl: String): Int? = seedColorFinder.peek(coverUrl)

    suspend operator fun invoke(coverUrl: String, cover: Picture): Int? = seedColorFinder.find(coverUrl, cover)
}
