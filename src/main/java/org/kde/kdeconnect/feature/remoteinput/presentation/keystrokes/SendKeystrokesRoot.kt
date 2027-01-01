/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.device.DeviceType
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.components.SectionHeader
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes.components.KeystrokeTargetCard
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SendKeystrokesRoot(
    receivedText: String,
    paddingValues: PaddingValues,
    onFinished: () -> Unit,
    viewModel: SendKeystrokesViewModel = koinViewModel { parametersOf(receivedText) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    LifecycleStartEffect(viewModel) {
        viewModel.onAction(SendKeystrokesAction.ScreenStarted)
        onStopOrDispose {}
    }
    LaunchedEffect(viewModel, context, resources) {
        viewModel.events.collect { event ->
            when (event) {
                SendKeystrokesEvent.NotAllowed ->
                    Toast.makeText(context, R.string.sendkeystrokes_disabled_toast, Toast.LENGTH_LONG).show()
                is SendKeystrokesEvent.Sent -> if (event.text.isNotEmpty()) {
                    val message = resources.getString(R.string.sendkeystrokes_sent_text, event.text, event.deviceName)
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
            currentOnFinished()
        }
    }
    val title = stringResource(R.string.pref_plugin_mousepad_send_keystrokes)
    ScreenChromeEffect(remember(title) { ScreenChrome(title = title) })

    SendKeystrokesScreen(state = state, onAction = viewModel::onAction, paddingValues = paddingValues)
}

@Composable
fun SendKeystrokesScreen(
    state: SendKeystrokesState,
    onAction: (SendKeystrokesAction) -> Unit,
    paddingValues: PaddingValues,
) {
    val targets = state.targets ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        KdeTextField(
            value = state.text,
            onValueChange = { onAction(SendKeystrokesAction.ChangeText(it)) },
            label = stringResource(R.string.sendkeystrokes_textbox_hint),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
        )
        SectionHeader(title = stringResource(R.string.sendkeystrokes_send_to))
        if (targets.isEmpty()) {
            Text(
                text = stringResource(R.string.device_list_empty),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpacingTokens.md),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            LazyColumn {
                items(items = targets, key = { it.id }) { target ->
                    KeystrokeTargetCard(target = target, onClick = { onAction(SendKeystrokesAction.Send(target)) })
                }
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun SendKeystrokesPreview() {
    KdeTheme {
        SendKeystrokesScreen(
            state = SendKeystrokesState(
                text = "493 201",
                targets = listOf(KeystrokeTarget("1", "Studio Laptop", DeviceType.LAPTOP)),
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
