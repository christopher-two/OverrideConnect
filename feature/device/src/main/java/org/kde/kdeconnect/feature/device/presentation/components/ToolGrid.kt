/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.gridTileShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.device.R
import org.kde.kdeconnect.feature.device.domain.model.PluginTool

@Composable
internal fun ToolGrid(
    tools: List<PluginTool>,
    onToolClick: (PluginTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = LocalResources.current.getInteger(R.integer.plugins_columns)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        tools.chunked(columns).forEachIndexed { row, rowTools ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
            ) {
                rowTools.forEachIndexed { column, tool ->
                    ToolTile(
                        tool = tool,
                        index = row * columns + column,
                        onClick = { onToolClick(tool) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - rowTools.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ToolTile(
    tool: PluginTool,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        onClick = onClick,
        shape = gridTileShape(index),
        color = when (index) {
            0 -> MaterialTheme.colorScheme.tertiaryContainer
            3 -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceBright
        },
        modifier = modifier
            .height(128.dp)
            .semantics { role = Role.Button },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = tool.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun ToolGridPreview() {
    KdeTheme {
        ToolGrid(
            tools = listOf(
                PluginTool("1", PluginKeys.MOUSEPAD, "Remote input"),
                PluginTool("2", PluginKeys.SHARE, "Send files"),
                PluginTool("3", PluginKeys.RUN_COMMAND, "Run command"),
            ),
            onToolClick = {},
        )
    }
}
