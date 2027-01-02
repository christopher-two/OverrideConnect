/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository

class GetLicensesUseCase(
    private val aboutRepository: AboutRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(): List<String> = withContext(dispatchers.io) { aboutRepository.getLicenses() }
}
