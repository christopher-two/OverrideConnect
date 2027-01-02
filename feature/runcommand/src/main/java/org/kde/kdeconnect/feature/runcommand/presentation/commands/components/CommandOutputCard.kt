/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.runcommand.R
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputLine
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputStatus

/** What the commands write, always with the latest line in view. */
@Composable
fun CommandOutputCard(
    output: List<CommandOutputLine>,
    canStop: Boolean,
    onStop: () -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(output.size) {
        if (output.isNotEmpty()) listState.animateScrollToItem(output.lastIndex)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = SpacingTokens.md),
        shape = ShapeTokens.prominent,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(SpacingTokens.md),
            ) {
                items(output) { line -> OutputLine(line) }
            }
            if (canStop) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(SpacingTokens.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                    IconButton(onClick = onStop) {
                        Icon(AppIcons.Stop, stringResource(R.string.runcommand_stop))
                    }
                }
            }
        }
    }
}

@Composable
private fun OutputLine(line: CommandOutputLine) {
    Text(
        text = line.text,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (line.status.isCommand) FontWeight.ExtraBold else FontWeight.Normal,
        color = when (line.status) {
            CommandOutputStatus.Successful -> MaterialTheme.colorScheme.primary
            CommandOutputStatus.Failed -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        },
    )
}

@KdeThemePreviews
@Composable
private fun CommandOutputCardPreview() {
    KdeTheme {
        CommandOutputCard(
            output = listOf(
                CommandOutputLine(CommandOutputStatus.Successful, "$ uptime"),
                CommandOutputLine(CommandOutputStatus.StandardOutput, "up 3 days"),
                CommandOutputLine(CommandOutputStatus.Running, "$ sleep 60"),
            ),
            canStop = true,
            onStop = {},
        )
    }
}
