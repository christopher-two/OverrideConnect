/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.link

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CommandLinkRoot(
    deviceId: String,
    commandKey: String,
    onCommandSent: () -> Unit,
    viewModel: CommandLinkViewModel = koinViewModel { parametersOf(deviceId, commandKey) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnCommandSent by rememberUpdatedState(onCommandSent)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                CommandLinkEvent.CommandSent -> currentOnCommandSent()
            }
        }
    }
    CommandLinkScreen(state)
}

@Composable
fun CommandLinkScreen(state: CommandLinkState) {
    val message = state.failure?.messageRes ?: return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(SpacingTokens.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
    }
}

@get:StringRes
private val CommandLinkResult.messageRes: Int?
    get() = when (this) {
        CommandLinkResult.Done -> null
        CommandLinkResult.UnknownDevice -> R.string.runcommand_nosuchdevice
        CommandLinkResult.NotPaired -> R.string.runcommand_notpaired
        CommandLinkResult.NotReachable -> R.string.runcommand_notreachable
        CommandLinkResult.PluginDisabled -> R.string.runcommand_noruncommandplugin
    }

@KdeThemePreviews
@Composable
private fun CommandLinkPreview() {
    KdeTheme {
        CommandLinkScreen(CommandLinkState(failure = CommandLinkResult.NotReachable))
    }
}
