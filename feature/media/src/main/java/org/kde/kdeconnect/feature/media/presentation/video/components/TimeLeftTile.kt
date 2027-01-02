/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.format.formatTime
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

@Composable
internal fun TimeLeftTile(
    video: VideoUi,
    position: () -> Long,
    style: TextStyle,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    TimeTile(
        label = stringResource(R.string.mpris_time_left),
        value = formatTime(video.timeLeft(position())),
        style = style,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier,
    )
}
