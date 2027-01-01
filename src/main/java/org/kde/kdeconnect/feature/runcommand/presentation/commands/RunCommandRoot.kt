/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.ui.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.core.ui.shell.ScreenFab
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputLine
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputStatus
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands
import org.kde.kdeconnect.feature.runcommand.presentation.commands.components.CommandOutputCard
import org.kde.kdeconnect.feature.runcommand.presentation.commands.components.CommandSetupDialog
import org.kde.kdeconnect.feature.runcommand.presentation.commands.components.RemoteCommandRow
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun RunCommandRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    viewModel: RunCommandViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel, context, clipboard) {
        viewModel.events.collect { event ->
            when (event) {
                RunCommandEvent.Close -> currentOnClose()
                is RunCommandEvent.CopyToClipboard -> {
                    clipboard.setClipEntry(ClipData.newPlainText("Command", event.link).toClipEntry())
                    Toast.makeText(context, R.string.clipboard_toast, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val deviceName = state.commands?.device?.name
    val hasOutput = !state.commands?.output.isNullOrEmpty()
    val canAddCommand = state.commands?.let { it.canAddCommand && it.device.isReachable } == true
    val clearLabel = stringResource(R.string.runcommand_clear_output)
    val addLabel = stringResource(R.string.runcommand_add_command_fab)
    ScreenChromeEffect(
        remember(deviceName, hasOutput, canAddCommand, clearLabel, addLabel, viewModel) {
            ScreenChrome(
                subtitle = deviceName,
                actions = if (hasOutput) {
                    listOf(ScreenAction(clearLabel) { viewModel.onAction(RunCommandAction.ClearOutput) })
                } else {
                    emptyList()
                },
                fab = if (canAddCommand) {
                    ScreenFab(addLabel, AppIcons.Add) { viewModel.onAction(RunCommandAction.AddCommand) }
                } else {
                    null
                },
            )
        }
    )

    RunCommandScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)

    if (state.isSetupExplained) {
        CommandSetupDialog(onDismiss = { viewModel.onAction(RunCommandAction.DismissSetup) })
    }
}

@Composable
fun RunCommandScreen(
    state: RunCommandState,
    onAction: (RunCommandAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val commands = state.commands ?: return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        if (commands.commands.isEmpty()) {
            NoCommands(canAddCommand = commands.canAddCommand)
        } else {
            CommandList(state = state, commands = commands, onAction = onAction)
        }
        DeviceDisconnectedOverlay(isReachable = commands.device.isReachable)
    }
}

@Composable
private fun CommandList(
    state: RunCommandState,
    commands: RemoteCommands,
    onAction: (RunCommandAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        KdeGroup {
            commands.commands.forEachIndexed { index, command ->
                RemoteCommandRow(
                    command = command,
                    canPin = state.canPinCommands,
                    onAction = onAction,
                    shape = segmentShape(index, commands.commands.size),
                )
            }
        }
        if (commands.output.isNotEmpty()) {
            CommandOutputCard(
                output = commands.output,
                canStop = state.canStop,
                onStop = { onAction(RunCommandAction.Stop) },
            )
        } else {
            Text(
                text = stringResource(R.string.runcommand_output_hint),
                modifier = Modifier.padding(horizontal = SpacingTokens.lg, vertical = SpacingTokens.sm),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // The button that floats never covers the last content
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun NoCommands(canAddCommand: Boolean) {
    val explanation = stringResource(R.string.addcommand_explanation)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SpacingTokens.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (canAddCommand) {
                explanation
            } else {
                explanation + "\n" + stringResource(R.string.addcommand_explanation2)
            },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@KdeThemePreviews
@Composable
private fun RunCommandPreview() {
    KdeTheme {
        RunCommandScreen(
            state = RunCommandState(
                commands = RemoteCommands(
                    device = DeviceStatus("Studio Laptop", isReachable = true),
                    commands = listOf(
                        RemoteCommand("1", "Lock screen", "loginctl lock-session"),
                        RemoteCommand("2", "Back up", "rsync -a ~/Documents /mnt/backup"),
                    ),
                    canAddCommand = true,
                    output = listOf(
                        CommandOutputLine(CommandOutputStatus.Running, "$ rsync -a ~/Documents /mnt/backup"),
                        CommandOutputLine(CommandOutputStatus.StandardOutput, "sending incremental file list"),
                    ),
                    isRunning = true,
                ),
                canStop = true,
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
