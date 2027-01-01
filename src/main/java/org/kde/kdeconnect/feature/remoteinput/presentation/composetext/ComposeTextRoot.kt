/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ComposeTextRoot(
    deviceId: String,
    paddingValues: PaddingValues,
    onClose: () -> Unit,
    viewModel: ComposeTextViewModel = koinViewModel { parametersOf(deviceId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                ComposeTextEvent.Close -> currentOnClose()
                ComposeTextEvent.DeviceNotReachable ->
                    Toast.makeText(context, R.string.error_not_reachable, Toast.LENGTH_SHORT).show()
            }
        }
    }
    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.onAction(ComposeTextAction.ScreenStopped) }
    }
    val clearLabel = stringResource(R.string.clear_compose)
    ScreenChromeEffect(
        remember(clearLabel, viewModel) {
            ScreenChrome(
                actions = listOf(
                    ScreenAction(clearLabel, isAlwaysShown = true) { viewModel.onAction(ComposeTextAction.Clear) }
                ),
            )
        }
    )

    ComposeTextScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@Composable
fun ComposeTextScreen(
    state: ComposeTextState,
    onAction: (ComposeTextAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .consumeWindowInsets(paddingValues)
            .imePadding()
            .padding(SpacingTokens.md),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        KdeTextField(
            value = state.text,
            onValueChange = { onAction(ComposeTextAction.ChangeText(it)) },
            modifier = Modifier
                .focusRequester(focusRequester)
                .fillMaxWidth()
                .weight(1f),
            placeholder = stringResource(R.string.compose_placeholder),
            textStyle = MaterialTheme.typography.titleLarge,
            singleLine = false,
            shape = ShapeTokens.expressive,
            containerColor = MaterialTheme.colorScheme.surfaceBright,
        )
        Button(
            onClick = { onAction(ComposeTextAction.Send) },
            enabled = state.text.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = ShapeTokens.hero,
        ) {
            Icon(
                imageVector = AppIcons.Upload,
                contentDescription = null,
                modifier = Modifier.padding(end = SpacingTokens.sm),
            )
            Text(
                text = stringResource(R.string.send_compose),
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun ComposeTextPreview() {
    KdeTheme {
        ComposeTextScreen(
            state = ComposeTextState(text = "See you at the station at five"),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
