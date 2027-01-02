/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.media.R

/** Shows for a moment where a double tap jumped to. */
@Composable
internal fun BoxScope.JumpFlash(isForward: Boolean, seconds: Int) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .align(if (isForward) Alignment.CenterEnd else Alignment.CenterStart)
            .fillMaxWidth(0.44f)
            .fillMaxHeight()
            .clip(if (isForward) ShapeTokens.pillStart else ShapeTokens.pillEnd)
            .background(colors.surface.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = (if (isForward) "+" else "−") + stringResource(R.string.mpris_seconds, seconds),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
        )
    }
}
