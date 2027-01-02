/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.R

/** Nothing is looked up until the user says so here. */
@Composable
internal fun LyricsConsent(onEnable: () -> Unit, onNotNow: (() -> Unit)?) {
    LyricsMessage(
        title = stringResource(R.string.mpris_lyrics_show),
        text = stringResource(R.string.mpris_lyrics_consent),
    ) {
        Button(
            onClick = onEnable,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(stringResource(R.string.mpris_lyrics_enable), fontWeight = FontWeight.ExtraBold)
        }
        if (onNotNow != null) {
            TextButton(onClick = onNotNow) { Text(stringResource(R.string.mpris_lyrics_not_now)) }
        }
    }
}
