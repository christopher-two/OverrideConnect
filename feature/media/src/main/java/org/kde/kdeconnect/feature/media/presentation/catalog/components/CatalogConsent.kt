/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.media.R

/** Asks whether titles may be sent to be looked up, saying what for and to whom. */
@Composable
internal fun CatalogConsent(onAnswer: (isAllowed: Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainer, ShapeTokens.expressive)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(colors.primaryContainer, ShapeTokens.tile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Info, null, Modifier.size(30.dp), tint = colors.onPrimaryContainer)
            }
            Text(
                text = stringResource(R.string.mpris_catalog_consent_title),
                style = typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 14.dp, bottom = 10.dp),
            )
            Text(
                text = stringResource(R.string.mpris_catalog_consent_text),
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = { onAnswer(true) },
                modifier = Modifier
                    .padding(top = 20.dp, bottom = 6.dp)
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(
                    text = stringResource(R.string.mpris_catalog_enable),
                    style = typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            TextButton(onClick = { onAnswer(false) }) {
                Text(stringResource(R.string.mpris_catalog_not_now), fontWeight = FontWeight.ExtraBold)
            }
        }
        Text(
            text = stringResource(UiR.string.tmdb_notice),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.lg),
            style = typography.labelSmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
