/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeDropdownMenu
import org.kde.kdeconnect.core.designsystem.components.KdeMenuItem
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.runcommand.R
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.presentation.commands.RunCommandAction

@Composable
fun RemoteCommandRow(
    command: RemoteCommand,
    canPin: Boolean,
    onAction: (RunCommandAction) -> Unit,
    shape: Shape,
) {
    val haptics = LocalHapticFeedback.current
    var isMenuExpanded by remember { mutableStateOf(false) }
    var pressOffset by remember { mutableStateOf(IntOffset.Zero) }
    Box {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceBright)
                .pointerInput(command.key) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        pressOffset = IntOffset(down.position.x.toInt(), down.position.y.toInt())
                    }
                }
                .combinedClickable(
                    onClick = { onAction(RunCommandAction.Run(command)) },
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        isMenuExpanded = true
                    },
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            KdeRowIcon(icon = command.icon)
            CommandTexts(command = command, modifier = Modifier.weight(1f))
            FilledTonalIconButton(
                onClick = { onAction(RunCommandAction.Run(command)) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(
                    imageVector = AppIcons.PlayArrow,
                    contentDescription = stringResource(R.string.runcommand_run_named, command.name),
                )
            }
        }
        // The menu opens where the finger is
        Box(modifier = Modifier.offset { pressOffset }) {
            KdeDropdownMenu(
                expanded = isMenuExpanded,
                onDismissRequest = { isMenuExpanded = false },
                items = listOfNotNull(
                    KdeMenuItem(stringResource(R.string.copy_url_to_clipboard)) {
                        isMenuExpanded = false
                        onAction(RunCommandAction.CopyLink(command))
                    },
                    if (canPin) {
                        KdeMenuItem(stringResource(R.string.add_to_home_screen)) {
                            isMenuExpanded = false
                            onAction(RunCommandAction.AddToHomeScreen(command))
                        }
                    } else {
                        null
                    },
                ),
            )
        }
    }
}

@Composable
private fun CommandTexts(command: RemoteCommand, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = command.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = command.command,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@KdeThemePreviews
@Composable
private fun RemoteCommandRowPreview() {
    KdeTheme {
        RemoteCommandRow(
            command = RemoteCommand("1", "Lock screen", "loginctl lock-session"),
            canPin = true,
            onAction = {},
            shape = segmentShape(0, 1),
        )
    }
}
