/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository

class FakeShareRepository(targets: List<ShareTarget> = emptyList()) : ShareRepository {

    val targets = MutableStateFlow(targets)
    val shared = mutableListOf<Pair<String, SharedContent>>()
    var result = ShareResult.Sent

    override fun observeTargets(): Flow<List<ShareTarget>> = targets

    override fun share(deviceId: String, content: SharedContent): ShareResult {
        shared += deviceId to content
        return result
    }

    override fun getFileName(uri: String): String = "name of $uri"
}
