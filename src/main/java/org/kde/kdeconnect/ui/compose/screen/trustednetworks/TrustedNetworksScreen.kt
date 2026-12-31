/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.trustednetworks

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.helpers.TrustedNetworkHelper
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.KdeShapeBadge
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TrustedNetworksScreen(onNavigateUp: () -> Unit) {
    val context = LocalContext.current
    val helper = remember(context) { TrustedNetworkHelper(context.applicationContext) }
    val networks = remember { mutableStateListOf<String>().apply { addAll(helper.trustedNetworks) } }

    var allowAll by remember { mutableStateOf(helper.allNetworksAllowed) }
    var showLocationPermissionDialog by remember { mutableStateOf(false) }
    var networkToDelete by remember { mutableStateOf<String?>(null) }
    var currentSsid by remember { mutableStateOf(runCatching { helper.getCurrentSSID() }.getOrNull()) }

    fun reloadCurrentSsid() {
        currentSsid = runCatching { helper.getCurrentSSID() }.getOrNull()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            helper.allNetworksAllowed = false
            allowAll = false
            reloadCurrentSsid()
        }
    }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.trusted_networks),
                navIcon = AppIcons.ArrowBack,
                navIconDescription = stringResource(R.string.navigate_up),
                navIconOnClick = onNavigateUp,
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 0.dp, bottom = 16.dp)
        ) {
            // Hero card: explains the current state, as in the mockup.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(MaterialTheme.colorScheme.surfaceBright)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                KdeShapeBadge(size = 96.dp, containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(
                        imageVector = AppIcons.Wifi,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(
                        if (allowAll) R.string.trusted_hero_any_title else R.string.trusted_hero_only_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (allowAll) R.string.trusted_hero_any_desc else R.string.trusted_hero_only_desc
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.allow_all_networks_row),
                    checked = allowAll,
                    onCheckedChange = { checked ->
                        if (helper.hasPermissions) {
                            helper.allNetworksAllowed = checked
                            allowAll = checked
                            reloadCurrentSsid()
                        } else {
                            allowAll = true
                            showLocationPermissionDialog = true
                        }
                    },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (allowAll) {
                    // Networks are not used while all networks are allowed.
                } else if (networks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_trusted_networks_list_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .height(100.dp)
                            .padding(horizontal = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(networks, key = { _, network -> network }) { index, network ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(segmentShape(index, networks.size))
                                    .background(MaterialTheme.colorScheme.surfaceBright)
                                    .clickable { networkToDelete = network }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = network,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            val ssid = currentSsid
            if (!allowAll && ssid != null && ssid !in networks) {
                Button(
                    onClick = {
                        if (!networks.contains(ssid)) {
                            networks.add(ssid)
                            helper.trustedNetworks = networks.toList()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(ButtonDefaults.LargeContainerHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
                ) {
                    Text(
                        text = stringResource(R.string.add_trusted_network, ssid),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }

    if (showLocationPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showLocationPermissionDialog = false },
            title = { Text(stringResource(R.string.location_permission_needed_title)) },
            text = { Text(stringResource(R.string.location_permission_needed_desc)) },
            confirmButton = {
                TextButton(onClick = {
                    showLocationPermissionDialog = false
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationPermissionDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    networkToDelete?.let { network ->
        AlertDialog(
            onDismissRequest = { networkToDelete = null },
            text = { Text("Delete $network ?") },
            confirmButton = {
                TextButton(onClick = {
                    networks.remove(network)
                    helper.trustedNetworks = networks.toList()
                    networkToDelete = null
                    reloadCurrentSsid()
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { networkToDelete = null }) {
                    Text("No")
                }
            },
        )
    }
}
