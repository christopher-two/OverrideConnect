/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.model.VideoMarks
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository

class VideoMarksRepositoryImpl : VideoMarksRepository {

    private val marks = MutableStateFlow<Map<String, VideoMarks>>(emptyMap())

    override fun observeMarks(deviceId: String, playerName: String): Flow<VideoMarks> =
        marks.map { it[keyOf(deviceId, playerName)] ?: VideoMarks() }.distinctUntilChanged()

    override fun update(deviceId: String, playerName: String, change: (VideoMarks) -> VideoMarks) {
        val key = keyOf(deviceId, playerName)
        marks.update { it + (key to change(it[key] ?: VideoMarks())) }
    }

    private fun keyOf(deviceId: String, playerName: String) = "$deviceId/$playerName"
}
