/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.model.Show
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogConsent
import org.kde.kdeconnect.feature.media.presentation.identify.components.IdentifySearch

/** Where the user says which film or episode is playing. */
@Composable
fun IdentifyScreen(
    state: IdentifyState,
    onAction: (IdentifyAction) -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IdentifyHeader(onClose)
            if (state.isAllowed == true) {
                IdentifySearch(state, onAction, Modifier.weight(1f))
                ConfirmButton(state, onAction)
                Text(
                    text = stringResource(R.string.mpris_catalog_source),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CatalogConsent(onAnswer = { onAction(IdentifyAction.SetConsent(it)) })
                }
            }
        }
    }
}

@Composable
private fun IdentifyHeader(onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledIconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(AppIcons.Close, stringResource(UiR.string.close))
        }
        Text(
            text = stringResource(R.string.mpris_catalog_identify),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ConfirmButton(state: IdentifyState, onAction: (IdentifyAction) -> Unit) {
    val isFilm = state.chosen?.isSeries == false
    Button(
        onClick = { onAction(IdentifyAction.Confirm) },
        enabled = state.pick != null,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        Text(
            text = stringResource(if (isFilm) R.string.mpris_catalog_use_film else R.string.mpris_catalog_use_episode),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@KdePortraitThemePreviews
@Composable
private fun IdentifyPreview() {
    val series = CatalogResult(7, isSeries = true, "Faro Norte", "Faro Norte", "2025", image = null)
    KdeTheme {
        IdentifyScreen(
            state = IdentifyState(
                name = "Faro Norte",
                isAllowed = true,
                results = listOf(series),
                chosen = series,
                show = Show(7, "Faro Norte", "2025", "Drama", null, listOf(Season(1, 8), Season(2, 8)), null),
                season = 2,
                episodes = listOf(Episode(1, "Uno", 48, null), Episode(2, "Dos", 50, null)),
                episode = 2,
            ),
            onAction = {},
            onClose = {},
        )
    }
}
