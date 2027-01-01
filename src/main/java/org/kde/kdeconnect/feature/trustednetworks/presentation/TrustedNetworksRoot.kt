/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.trustednetworks.presentation.components.DeleteNetworkDialog
import org.kde.kdeconnect.feature.trustednetworks.presentation.components.LocationPermissionDialog
import org.kde.kdeconnect.feature.trustednetworks.presentation.components.TrustedNetworkRow
import org.kde.kdeconnect.feature.trustednetworks.presentation.components.TrustedNetworksHero
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TrustedNetworksRoot(
    paddingValues: PaddingValues,
    viewModel: TrustedNetworksViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onAction(TrustedNetworksAction.LocationPermissionGranted)
    }

    LaunchedEffect(viewModel, locationPermissionLauncher) {
        viewModel.events.collect { event ->
            when (event) {
                TrustedNetworksEvent.RequestLocationPermission ->
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    TrustedNetworksScreen(
        state = state,
        onAction = viewModel::onAction,
        paddingValues = paddingValues,
    )
}

@Composable
fun TrustedNetworksScreen(
    state: TrustedNetworksState,
    onAction: (TrustedNetworksAction) -> Unit,
    paddingValues: PaddingValues,
) {
    // Reading the stored choices takes a moment; showing the defaults meanwhile would flash the wrong ones
    if (!state.isLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(bottom = SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            TrustedNetworksHero(
                isAnyNetworkTrusted = state.isAnyNetworkTrusted,
                modifier = Modifier.padding(horizontal = SpacingTokens.md),
            )
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.allow_all_networks_row),
                    checked = state.isAnyNetworkTrusted,
                    onCheckedChange = { onAction(TrustedNetworksAction.TrustAnyNetworkChange(it)) },
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                // The list has no effect while any network is trusted
                if (!state.isAnyNetworkTrusted) {
                    TrustedNetworksList(
                        networks = state.networks,
                        onNetworkClick = { onAction(TrustedNetworksAction.RequestDeletion(it)) },
                    )
                }
            }
            state.addableNetwork?.let { network ->
                AddNetworkButton(
                    network = network,
                    onClick = { onAction(TrustedNetworksAction.AddNetwork(network)) },
                )
            }
        }
    }

    if (state.isLocationPermissionDialogVisible) {
        LocationPermissionDialog(
            onAccept = { onAction(TrustedNetworksAction.AcceptLocationPermissionDialog) },
            onDismiss = { onAction(TrustedNetworksAction.DismissLocationPermissionDialog) },
        )
    }

    state.networkToDelete?.let { network ->
        DeleteNetworkDialog(
            network = network,
            onConfirm = { onAction(TrustedNetworksAction.ConfirmDeletion) },
            onDismiss = { onAction(TrustedNetworksAction.DismissDeletion) },
        )
    }
}

@Composable
private fun TrustedNetworksList(
    networks: List<String>,
    onNetworkClick: (String) -> Unit,
) {
    if (networks.isEmpty()) {
        Text(
            text = stringResource(R.string.empty_trusted_networks_list_text),
            modifier = Modifier.padding(horizontal = SpacingTokens.md),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.segment),
        ) {
            itemsIndexed(networks, key = { _, network -> network }) { index, network ->
                TrustedNetworkRow(
                    network = network,
                    shape = segmentShape(index, networks.size),
                    onClick = { onNetworkClick(network) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddNetworkButton(
    network: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.md)
            .height(ButtonDefaults.LargeContainerHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
    ) {
        Text(
            text = stringResource(R.string.add_trusted_network, network),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@KdeThemePreviews
@Composable
private fun TrustedNetworksPreview() {
    KdeTheme {
        TrustedNetworksScreen(
            state = TrustedNetworksState(
                isLoading = false,
                isAnyNetworkTrusted = false,
                networks = listOf("Home", "Office"),
                addableNetwork = "Library",
            ),
            onAction = {},
            paddingValues = PaddingValues(),
        )
    }
}
