/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import android.text.format.DateFormat
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import java.util.Date
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** The time of the day when it will end, if nobody stops it. */
@Composable
internal fun EndTimeTile(
    video: VideoUi,
    position: () -> Long,
    style: TextStyle,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val format = remember(context) { DateFormat.getTimeFormat(context) }
    TimeTile(
        label = stringResource(R.string.mpris_ends_at),
        value = format.format(Date(System.currentTimeMillis() + video.timeLeft(position()))),
        style = style,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}
