/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.kde.kdeconnect.core.designsystem.components.KdeThickSlider
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R

/**
 * The volume of the player, and the way to the outputs of the other device.
 *
 * @param volume null if it can't be changed
 * @param onOpenOutputs null if the other device doesn't tell them
 */
@Composable
internal fun VolumeRow(
    volume: Int?,
    onVolumeChange: (Int) -> Unit,
    onOpenOutputs: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (volume != null) {
            val volumeLabel = stringResource(R.string.mpris_volume)
            var value by remember(volume) { mutableFloatStateOf(volume.toFloat()) }
            KdeThickSlider(
                value = value,
                onValueChange = {
                    value = it
                    onVolumeChange(it.roundToInt())
                },
                onValueChangeFinished = null,
                valueRange = 0f..100f,
                icon = AppIcons.VolumeUp,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = volumeLabel },
            )
        }
        if (onOpenOutputs != null) {
            FilledIconButton(
                onClick = onOpenOutputs,
                shape = ShapeTokens.tile,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.size(44.dp),
            ) {
                Icon(AppIcons.Speaker, stringResource(R.string.mpris_computer_volume))
            }
        }
    }
}
