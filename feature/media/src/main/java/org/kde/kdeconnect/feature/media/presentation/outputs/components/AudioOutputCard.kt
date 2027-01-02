/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.outputs.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.kde.kdeconnect.core.designsystem.components.KdeThickSlider
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.model.OutputKind

/** The one in use stands out. */
@Composable
internal fun AudioOutputCard(output: AudioOutput, onSend: (AudioOutputCommand) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (output.isInUse) colors.onPrimaryContainer else colors.onSurface
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShapeTokens.expressive)
            .background(if (output.isInUse) colors.primaryContainer else colors.surfaceBright)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(imageVector = output.kind.icon, contentDescription = null, tint = contentColor)
            Text(
                text = output.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            UseButton(isInUse = output.isInUse, onUse = { onSend(AudioOutputCommand.Use) })
        }
        VolumeSlider(output = output, onSend = onSend)
    }
}

private val OutputKind.icon: ImageVector
    get() = when (this) {
        OutputKind.Speaker -> AppIcons.Speaker
        OutputKind.Headphones -> AppIcons.Headphones
        OutputKind.Screen -> AppIcons.Monitor
    }

@Composable
private fun UseButton(isInUse: Boolean, onUse: () -> Unit) {
    if (!isInUse) {
        FilledTonalButton(
            onClick = onUse,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(text = stringResource(R.string.volume_use))
        }
        return
    }
    // It's already in use, so there is nothing left to do with it
    Button(onClick = {}) {
        Icon(imageVector = AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(text = stringResource(R.string.volume_in_use), modifier = Modifier.padding(start = 6.dp))
    }
}

/** A thick slider whose icon mutes: the tap area is over it. */
@Composable
private fun VolumeSlider(output: AudioOutput, onSend: (AudioOutputCommand) -> Unit) {
    var dragged by remember(output.id) { mutableStateOf<Float?>(null) }
    val muteLabel = stringResource(R.string.mute)
    Box(modifier = Modifier.fillMaxWidth()) {
        KdeThickSlider(
            value = dragged ?: output.volume.toFloat(),
            onValueChange = {
                dragged = it
                onSend(AudioOutputCommand.SetVolume(it.roundToInt()))
            },
            onValueChangeFinished = {
                dragged?.let { onSend(AudioOutputCommand.SetVolume(it.roundToInt())) }
                dragged = null
            },
            valueRange = 0f..output.maxVolume.coerceAtLeast(1).toFloat(),
            icon = if (output.isMuted) AppIcons.VolumeOff else AppIcons.VolumeUp,
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(width = 56.dp, height = 44.dp)
                .clickable { onSend(AudioOutputCommand.SetMuted(!output.isMuted)) }
                .semantics { contentDescription = muteLabel },
        )
    }
}
