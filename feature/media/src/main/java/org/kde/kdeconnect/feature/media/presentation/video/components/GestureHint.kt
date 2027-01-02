/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** Says what can be done over the picture. */
@Composable
internal fun GestureHint(video: VideoUi) {
    val text = when {
        video.canSeek && video.volume != null -> stringResource(R.string.mpris_gesture_hint, video.stepSeconds)
        video.canSeek -> stringResource(R.string.mpris_gesture_hint_seek, video.stepSeconds)
        video.volume != null -> stringResource(R.string.mpris_gesture_hint_volume)
        else -> return
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.xs),
    )
}
