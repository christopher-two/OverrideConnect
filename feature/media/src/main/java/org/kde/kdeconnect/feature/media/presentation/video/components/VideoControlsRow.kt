/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** On wide screens with a poster below the picture, the controls share one row if they fit. */
@Composable
internal fun VideoControlsRow(video: VideoUi, onAction: (PlayerAction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 700.dp) {
            Row(
                Modifier.height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VideoTransport(
                    video = video,
                    onAction = onAction,
                    modifier = Modifier
                        .width(230.dp)
                        .fillMaxHeight(),
                )
                Box(Modifier.weight(1f)) { VideoButtons(video, onAction) }
                Box(Modifier.width(200.dp)) { VideoVolume(video, onAction) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                VideoTransport(video, onAction, Modifier.height(72.dp))
                VideoButtons(video, onAction)
                VideoVolume(video, onAction)
            }
        }
    }
}
