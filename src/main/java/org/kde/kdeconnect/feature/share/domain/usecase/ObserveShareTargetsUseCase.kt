/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository

class ObserveShareTargetsUseCase(
    private val shareRepository: ShareRepository,
    private val dispatchers: AppDispatchers,
) {
    /** The devices that [content] can be sent to. Without it, only the reachable ones. */
    operator fun invoke(content: SharedContent? = null): Flow<List<ShareTarget>> =
        shareRepository.observeTargets()
            .map { targets -> targets.filter { it.isReachable || content is SharedContent.Links } }
            .distinctUntilChanged()
            .flowOn(dispatchers.io)
}
