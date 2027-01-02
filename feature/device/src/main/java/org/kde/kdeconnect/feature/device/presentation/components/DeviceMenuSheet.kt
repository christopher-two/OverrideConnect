/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.device.R
import org.kde.kdeconnect.feature.device.presentation.DeviceAction
import org.kde.kdeconnect.feature.device.presentation.DeviceState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DeviceMenuSheet(
    state: DeviceState,
    onAction: (DeviceAction) -> Unit,
    onOpenPluginList: () -> Unit,
    onRunTool: (toolId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    fun dismissAnd(action: () -> Unit): () -> Unit = {
        onDismiss()
        action()
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        shape = ShapeTokens.sheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SpacingTokens.lg),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val quickActions = state.device?.quickActions.orEmpty()
            if (quickActions.isNotEmpty()) {
                KdeGroup {
                    quickActions.forEach { action ->
                        PreferenceRow(
                            title = action.name,
                            summary = if (action.pluginKey == PluginKeys.FIND_REMOTE_DEVICE) {
                                stringResource(R.string.device_ring_summary)
                            } else {
                                null
                            },
                            icon = action.icon,
                            // No chevron, as nothing opens
                            trailing = {},
                            onClick = dismissAnd { onRunTool(action.id) },
                        )
                    }
                }
            }
            if (state.hasMenu) {
                KdeGroup {
                    if (state.canOpenPluginList) {
                        PreferenceRow(
                            title = stringResource(UiR.string.device_menu_plugins),
                            icon = AppIcons.Settings,
                            onClick = dismissAnd(onOpenPluginList),
                        )
                    }
                    if (state.canShowEncryption) {
                        PreferenceRow(
                            title = stringResource(R.string.encryption_info_title),
                            icon = AppIcons.Key,
                            onClick = dismissAnd { onAction(DeviceAction.ShowEncryption) },
                        )
                    }
                    if (state.canCancelPairing) {
                        PreferenceRow(
                            title = stringResource(R.string.cancel_pairing),
                            icon = AppIcons.Close,
                            trailing = {},
                            onClick = dismissAnd { onAction(DeviceAction.CancelPairing) },
                        )
                    }
                }
            }
            if (state.canUnpair) {
                UnpairButton(onClick = dismissAnd { onAction(DeviceAction.Unpair) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnpairButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.md)
            .height(ButtonDefaults.LargeContainerHeight),
        contentPadding = ButtonDefaults.LargeContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Icon(
            imageVector = AppIcons.Delete,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.LargeIconSize),
        )
        Spacer(modifier = Modifier.width(SpacingTokens.sm))
        Text(
            text = stringResource(R.string.device_menu_unpair),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
