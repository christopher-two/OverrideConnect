/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository

class GetSharedFileNameUseCase(
    private val shareRepository: ShareRepository,
    private val dispatchers: AppDispatchers,
) {
    /** The name of the first file of [files]. */
    suspend operator fun invoke(files: SharedContent.Files): String? =
        withContext(dispatchers.io) { files.uris.firstOrNull()?.let(shareRepository::getFileName) }
}
