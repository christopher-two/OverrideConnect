/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository

class ShareContentUseCase(
    private val shareRepository: ShareRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Returns once the files have been opened: from then on, the permission to read them isn't needed. */
    suspend operator fun invoke(deviceId: String, content: SharedContent): ShareResult =
        withContext(dispatchers.io) { shareRepository.share(deviceId, content) }
}
