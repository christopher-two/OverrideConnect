/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.gestures

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.roundToInt
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** What the finger is doing over the picture of a video. */
@Stable
internal class VideoGestureState {

    /** Where the drag would leave the video, while it lasts. */
    var target by mutableStateOf<Long?>(null)
        private set

    /** How far that is from where it was. */
    var targetOffset by mutableLongStateOf(0L)
        private set

    /** The volume while it's being dragged. */
    var volume by mutableStateOf<Int?>(null)
        private set

    private var axis = VideoDragAxis.Undecided
    private var total = Offset.Zero
    private var origin = 0L
    private var startVolume = 0

    fun startDrag(positionMs: Long, volume: Int?) {
        axis = VideoDragAxis.Undecided
        total = Offset.Zero
        origin = positionMs
        startVolume = volume ?: 0
    }

    /** @return the volume that the drag asks for, if it's a new one */
    fun drag(amount: Offset, size: IntSize, video: VideoUi): Int? {
        total += amount
        if (axis == VideoDragAxis.Undecided) {
            axis = if (abs(total.x) > abs(total.y)) VideoDragAxis.Seek else VideoDragAxis.Volume
        }
        if (axis == VideoDragAxis.Seek && video.canSeek) {
            val span = minOf(SEEK_SPAN_MS, video.lengthMs)
            val moment = (origin + (total.x / size.width * span).toLong()).coerceIn(0, video.lengthMs)
            target = moment
            targetOffset = moment - origin
        }
        if (axis == VideoDragAxis.Volume && video.volume != null) {
            val value = (startVolume - total.y / size.height * 100).coerceIn(0f, 100f).roundToInt()
            if (value != volume) {
                volume = value
                return value
            }
        }
        return null
    }

    /** @return where to move the video, if that is what the drag was for */
    fun endDrag(): Long? = target.also { cancelDrag() }

    fun cancelDrag() {
        target = null
        volume = null
    }

    private companion object {
        /** How far a drag across the whole picture moves through the video, at most. */
        const val SEEK_SPAN_MS = 300_000L
    }
}
