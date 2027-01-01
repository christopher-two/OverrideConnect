/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components.NotificationAppIcon
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components.NotificationAppOptionsDialog
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components.NotificationAppRow
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components.NotificationPrivacyDialog
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

/** @param header what goes before the apps */
@Composable
internal fun NotificationAppsRoot(
    header: @Composable () -> Unit,
    paddingValues: PaddingValues,
    viewModel: NotificationAppsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NotificationAppsScreen(
        state = state,
        header = header,
        onAction = viewModel::onAction,
        paddingValues = paddingValues,
    )

    val privacy = state.openPrivacy
    if (privacy != null) {
        NotificationPrivacyDialog(
            privacy = privacy,
            onChange = { viewModel.onAction(NotificationAppsAction.ChangePrivacy(it)) },
            onDismiss = { viewModel.onAction(NotificationAppsAction.CloseOptions) },
        )
    } else if (state.openApp != null) {
        NotificationAppOptionsDialog(
            onOpenPrivacy = { viewModel.onAction(NotificationAppsAction.OpenPrivacy) },
            onDismiss = { viewModel.onAction(NotificationAppsAction.CloseOptions) },
        )
    }
}

@Composable
internal fun NotificationAppsScreen(
    state: NotificationAppsState,
    header: @Composable () -> Unit,
    onAction: (NotificationAppsAction) -> Unit,
    paddingValues: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        header()
        Text(
            text = stringResource(R.string.filter_apps_info),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = SpacingTokens.md, vertical = 12.dp),
        )
        KdeTextField(
            value = state.query,
            onValueChange = { onAction(NotificationAppsAction.Search(it)) },
            placeholder = stringResource(R.string.notifications_search_apps),
            leadingIcon = AppIcons.Search,
            shape = ShapeTokens.pill,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.md),
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        if (state.apps == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            NotificationAppList(state = state, onAction = onAction, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun NotificationAppList(
    state: NotificationAppsState,
    onAction: (NotificationAppsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowCount = state.shownApps.size + 1
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = SpacingTokens.md, end = SpacingTokens.md, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        item(key = ALL_APPS_KEY) {
            NotificationAppRow(
                name = stringResource(R.string.notifications_all_apps),
                isEnabled = state.areEnabledByDefault,
                onEnabledChange = { onAction(NotificationAppsAction.SetAllEnabled(it)) },
                onLongClick = null,
                modifier = Modifier.clip(segmentShape(0, rowCount)),
            ) {
                KdeRowIcon(icon = AppIcons.Notifications)
            }
        }
        itemsIndexed(items = state.shownApps, key = { _, app -> app.packageName }) { index, app ->
            NotificationAppRow(
                name = app.name,
                isEnabled = app.isEnabled,
                onEnabledChange = { onAction(NotificationAppsAction.SetEnabled(app, it)) },
                onLongClick = { onAction(NotificationAppsAction.OpenOptions(app)) },
                modifier = Modifier.clip(segmentShape(index + 1, rowCount)),
            ) {
                NotificationAppIcon(app.icon)
            }
        }
    }
}

private const val ALL_APPS_KEY = "__all__"

@KdeThemePreviews
@Composable
private fun NotificationAppsPreview() {
    KdeTheme {
        NotificationAppsScreen(
            state = NotificationAppsState(
                apps = listOf(
                    NotificationApp("a", "Calendar", icon = null, isEnabled = true),
                    NotificationApp("b", "Messages", icon = null, isEnabled = false),
                ),
            ),
            header = {},
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
