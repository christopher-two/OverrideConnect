/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.PluginKeys
import org.kde.kdeconnect.core.ui.components.PluginStatsDialog
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginCategory
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSection
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSummary
import org.kde.kdeconnect.feature.pluginlist.presentation.components.PluginRow
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PluginListRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onOpenPlugin: (pluginKey: String) -> Unit,
    onClose: () -> Unit,
    viewModel: PluginListViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                PluginListEvent.Close -> currentOnClose()
            }
        }
    }

    val subtitle = state.deviceName?.let { stringResource(R.string.plugins_subtitle, it) }
    val statsLabel = stringResource(R.string.plugin_stats)
    ScreenChromeEffect(
        remember(subtitle, statsLabel, viewModel) {
            ScreenChrome(
                subtitle = subtitle,
                actions = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) {
                    listOf(ScreenAction(statsLabel) { viewModel.onAction(PluginListAction.ShowStats) })
                } else {
                    emptyList()
                },
            )
        }
    )

    PluginListScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenPlugin = onOpenPlugin,
        paddingValues = paddingValues,
    )

    state.stats?.let { stats ->
        PluginStatsDialog(stats = stats, onDismiss = { viewModel.onAction(PluginListAction.HideStats) })
    }
}

@Composable
fun PluginListScreen(
    state: PluginListState,
    onAction: (PluginListAction) -> Unit,
    onOpenPlugin: (pluginKey: String) -> Unit,
    paddingValues: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(start = SpacingTokens.md, end = SpacingTokens.md, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        state.sections.forEach { section ->
            item(key = section.category) {
                PreferenceCategory(title = stringResource(section.category.titleRes))
            }
            itemsIndexed(items = section.plugins, key = { _, plugin -> plugin.key }) { index, plugin ->
                PluginRow(
                    plugin = plugin,
                    onClick = {
                        if (plugin.canOpenSettings) {
                            onOpenPlugin(plugin.key)
                        } else {
                            onAction(PluginListAction.SetPluginEnabled(plugin.key, !plugin.isEnabled))
                        }
                    },
                    onEnabledChange = { onAction(PluginListAction.SetPluginEnabled(plugin.key, it)) },
                    modifier = Modifier.clip(segmentShape(index, section.plugins.size)),
                )
            }
        }
    }
}

@get:StringRes
private val PluginCategory.titleRes: Int
    get() = when (this) {
        PluginCategory.Control -> R.string.plugins_section_control
        PluginCategory.Sync -> R.string.plugins_section_sync
        PluginCategory.Reach -> R.string.plugins_section_reach
        PluginCategory.Other -> R.string.plugins_section_other
    }

@KdeThemePreviews
@Composable
private fun PluginListPreview() {
    KdeTheme {
        PluginListScreen(
            state = PluginListState(
                deviceName = "Studio Laptop",
                sections = listOf(
                    PluginSection(
                        category = PluginCategory.Control,
                        plugins = listOf(
                            PluginSummary(
                                key = PluginKeys.MOUSEPAD,
                                name = "Remote input",
                                description = "",
                                isEnabled = true,
                                canOpenSettings = true,
                            ),
                            PluginSummary(
                                key = PluginKeys.RUN_COMMAND,
                                name = "Run command",
                                description = "Trigger remote commands from your phone",
                                isEnabled = false,
                                canOpenSettings = false,
                            ),
                        ),
                    ),
                ),
            ),
            onAction = {},
            onOpenPlugin = {},
            paddingValues = PaddingValues(),
        )
    }
}
