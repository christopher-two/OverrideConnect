/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import org.kde.kdeconnect.core.designsystem.shapes.horizontalSegmentShape
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** The time left and the time it will end, side by side. */
@Composable
internal fun TimeTiles(video: VideoUi, position: () -> Long, height: Dp, style: TextStyle) {
    if (video.lengthMs <= 0) return
    Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
        val tile = Modifier
            .weight(1f)
            .height(height)
        TimeLeftTile(video, position, style, horizontalSegmentShape(0, 2), tile)
        EndTimeTile(video, position, style, horizontalSegmentShape(1, 2), tile)
    }
}
