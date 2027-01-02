/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent

interface ShareRepository {

    /** The paired devices that take what is shared, reachable or not. */
    fun observeTargets(): Flow<List<ShareTarget>>

    /** Returns once the files have been opened: from then on, the permission to read them isn't needed. */
    fun share(deviceId: String, content: SharedContent): ShareResult

    fun getFileName(uri: String): String?
}
