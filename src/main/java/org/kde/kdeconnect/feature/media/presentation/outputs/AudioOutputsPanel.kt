/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.outputs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.OutputKind
import org.kde.kdeconnect.feature.media.presentation.outputs.components.AudioOutputCard

/** The outputs of the other device, each one with its volume. */
@Composable
fun AudioOutputsPanel(
    state: AudioOutputsState,
    onAction: (AudioOutputsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = SpacingTokens.md, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        items(items = state.outputs, key = { it.id }) { output ->
            AudioOutputCard(output = output, onSend = { onAction(AudioOutputsAction.Send(output.id, it)) })
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun AudioOutputsPanelPreview() {
    KdeTheme {
        AudioOutputsPanel(
            state = AudioOutputsState(
                listOf(
                    AudioOutput("a", "Speakers", OutputKind.Speaker, 60, 100, isMuted = false, isInUse = true),
                    AudioOutput("b", "Headset", OutputKind.Headphones, 30, 100, isMuted = true, isInUse = false),
                )
            ),
            onAction = {},
        )
    }
}
