/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.model.VideoMarks

/** Kept while the app runs, for each player. */
interface VideoMarksRepository {

    fun observeMarks(deviceId: String, playerName: String): Flow<VideoMarks>

    fun update(deviceId: String, playerName: String, change: (VideoMarks) -> VideoMarks)
}
