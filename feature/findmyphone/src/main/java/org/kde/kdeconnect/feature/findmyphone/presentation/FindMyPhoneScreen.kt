/* SPDX-FileCopyrightText: 2018 Nicolas Fella <nicolas.fella@gmx.de>
 * SPDX-FileCopyrightText: 2015 David Edmundson <david@davidedmundson.co.uk>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.components.KdeTopAppBar
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import androidx.compose.runtime.Composable
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.findmyphone.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FindMyPhoneScreen(state: FindMyPhoneState, onClose: () -> Unit) {
    Scaffold(
        topBar = {
            // Single row: only the back action, no title.
            KdeTopAppBar(
                title = "",
                navIcon = AppIcons.ArrowBack,
                navIconDescription = stringResource(UiR.string.navigate_up),
                navIconOnClick = onClose,
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Double expressive badge: a large primary cookie with a primaryContainer cookie and a bell.
                KdeShapeBadge(size = 300.dp, containerColor = MaterialTheme.colorScheme.primary) {
                    KdeShapeBadge(size = 180.dp, containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(
                            imageVector = AppIcons.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(76.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.findmyphone_right_here),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.findmyphone_ringing_this_phone, state.deviceName),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Very large "Found it" button at the bottom.
            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .padding(bottom = 32.dp),
                shape = ShapeTokens.pill,
                contentPadding = PaddingValues(horizontal = 22.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = stringResource(UiR.string.findmyphone_found),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun FindMyPhoneScreenPreview() {
    KdeTheme {
        FindMyPhoneScreen(state = FindMyPhoneState(deviceName = "ThinkPad X1"), onClose = {})
    }
}
