/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.device.DeviceType
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.presentation.components.ShareTargetCard
import org.kde.kdeconnect.feature.share.presentation.components.SharedContentCard
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ShareRoot(
    content: SharedContent,
    chosenDeviceId: String?,
    paddingValues: PaddingValues,
    onFinished: () -> Unit,
    viewModel: ShareViewModel = koinViewModel { parametersOf(content, chosenDeviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    LifecycleStartEffect(viewModel) {
        viewModel.onAction(ShareAction.ScreenStarted)
        onStopOrDispose {}
    }
    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                is ShareEvent.Finished -> {
                    event.result.messageRes?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                    currentOnFinished()
                }
            }
        }
    }

    val title = stringResource(R.string.share_to)
    val refreshLabel = stringResource(R.string.refresh)
    ScreenChromeEffect(
        remember(title, refreshLabel, viewModel) {
            ScreenChrome(
                title = title,
                actions = listOf(
                    ScreenAction(refreshLabel, AppIcons.Refresh) { viewModel.onAction(ShareAction.Refresh) }
                ),
            )
        }
    )

    ShareScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@get:StringRes
private val ShareResult.messageRes: Int?
    get() = when (this) {
        ShareResult.Sent, ShareResult.PluginDisabled -> null
        ShareResult.SavedForLater -> R.string.unreachable_share_toast
        ShareResult.NotReachable -> R.string.error_not_reachable
        ShareResult.UnknownDevice -> R.string.unknown_device
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShareScreen(
    state: ShareState,
    onAction: (ShareAction) -> Unit,
    paddingValues: PaddingValues,
) {
    if (state.isTargetChosen) return
    val pullToRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onAction(ShareAction.Refresh) },
        modifier = Modifier.padding(paddingValues),
        state = pullToRefreshState,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = pullToRefreshState,
                isRefreshing = state.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = SpacingTokens.md,
                    end = SpacingTokens.md,
                    top = SpacingTokens.sm,
                    bottom = SpacingTokens.md,
                ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            SharedContentCard(content = state.content, fileName = state.fileName)
            Text(
                text = stringResource(R.string.devices),
                modifier = Modifier.padding(start = SpacingTokens.sm, top = SpacingTokens.sm),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            state.targets.forEach { target ->
                ShareTargetCard(target = target, onClick = { onAction(ShareAction.ChooseTarget(target.id)) })
            }
            if (state.content is SharedContent.Links) {
                Text(
                    text = stringResource(R.string.share_offline_note),
                    modifier = Modifier.padding(horizontal = SpacingTokens.sm, vertical = SpacingTokens.xs),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun SharePreview() {
    KdeTheme {
        ShareScreen(
            state = ShareState(
                content = SharedContent.Links(listOf("https://kde.org/applications")),
                targets = listOf(
                    ShareTarget("1", "Studio Laptop", DeviceType.LAPTOP, isReachable = true),
                    ShareTarget("2", "Pixel", DeviceType.PHONE, isReachable = false),
                ),
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
