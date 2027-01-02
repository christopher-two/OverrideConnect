/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.ui.components.icon
import org.kde.kdeconnect.feature.device.R
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails

/** To pair with a device within reach, whoever asks for it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DevicePairingContent(
    device: DeviceDetails,
    error: String?,
    onRequestPairing: () -> Unit,
    onAcceptPairing: () -> Unit,
    onRejectPairing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = SpacingTokens.lg, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.md),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // On a short screen the buttons must not cover the code
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.xl),
            ) {
                PairedDevices(type = device.type)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = when {
                            error != null -> error
                            device.pairState == PairState.Requested -> stringResource(R.string.pair_requested)
                            else -> stringResource(R.string.device_pair_with_name, device.name)
                        },
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.device_pair_explanation),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                if (device.pairState != PairState.NotPaired && !device.verificationKey.isNullOrEmpty()) {
                    VerificationCode(code = device.verificationKey)
                }
                if (device.pairState == PairState.Requested) {
                    LoadingIndicator(modifier = Modifier.size(56.dp))
                }
            }
        }
        PairingButtons(
            pairState = device.pairState,
            onRequestPairing = onRequestPairing,
            onAcceptPairing = onAcceptPairing,
            onRejectPairing = onRejectPairing,
        )
    }
}

/** This device and the other one. */
@Composable
private fun PairedDevices(type: DeviceType) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KdeShapeBadge(
            size = 96.dp,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Icon(
                imageVector = AppIcons.PhoneAndroid,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp),
            )
        }
        Text(
            text = "•••",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.primary,
        )
        KdeShapeBadge(
            size = 96.dp,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PairingButtons(
    pairState: PairState,
    onRequestPairing: () -> Unit,
    onAcceptPairing: () -> Unit,
    onRejectPairing: () -> Unit,
) {
    val buttonModifier = Modifier
        .fillMaxWidth()
        .height(ButtonDefaults.LargeContainerHeight)
    Column(
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        if (pairState == PairState.NotPaired) {
            Button(
                onClick = onRequestPairing,
                modifier = buttonModifier,
                contentPadding = ButtonDefaults.LargeContentPadding,
            ) {
                Text(
                    text = stringResource(R.string.request_pairing),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (pairState == PairState.RequestedByPeer) {
            Button(
                onClick = onAcceptPairing,
                modifier = buttonModifier,
                contentPadding = ButtonDefaults.LargeContentPadding,
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.LargeIconSize),
                )
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(
                    text = stringResource(R.string.pairing_accept),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            FilledTonalButton(
                onClick = onRejectPairing,
                modifier = buttonModifier,
                contentPadding = ButtonDefaults.LargeContentPadding,
            ) {
                Text(
                    text = stringResource(R.string.pairing_reject),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun DevicePairingContentPreview(
    @PreviewParameter(PairStatePreviewProvider::class) pairState: PairState,
) {
    KdeTheme {
        DevicePairingContent(
            device = DeviceDetails(
                id = "1",
                name = "Studio Laptop",
                type = DeviceType.LAPTOP,
                isReachable = true,
                pairState = pairState,
                verificationKey = "AFCFB726",
            ),
            error = null,
            onRequestPairing = {},
            onAcceptPairing = {},
            onRejectPairing = {},
        )
    }
}
