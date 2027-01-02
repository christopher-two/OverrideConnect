/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.catalog.components.EpisodeRow
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyAction
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyState

/** The search, what it finds, and the episodes of the series that is chosen. */
@Composable
internal fun IdentifySearch(
    state: IdentifyState,
    onAction: (IdentifyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    // New results start at the top: the list would otherwise stay on whatever it was showing
    LaunchedEffect(state.results, state.show?.id) { list.scrollToItem(0) }
    val hint = state.site?.let { stringResource(R.string.mpris_catalog_identify_site, it) }
        ?: stringResource(R.string.mpris_catalog_identify_hint)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        KdeTextField(
            value = state.name,
            onValueChange = { onAction(IdentifyAction.ChangeName(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(R.string.mpris_catalog_search),
            leadingIcon = AppIcons.Search,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = list,
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        ) {
            val results = state.visibleResults
            itemsIndexed(results, key = { _, it -> "${it.isSeries}-${it.id}" }) { index, result ->
                ResultRow(
                    result = result,
                    seasonCount = state.seasons.size.takeIf { state.show != null },
                    isChosen = result == state.chosen,
                    index = index,
                    count = results.size,
                    onClick = {
                        // The keyboard would cover the episodes
                        focus.clearFocus()
                        onAction(IdentifyAction.ToggleResult(result))
                    },
                )
            }
            if (state.show != null) {
                item(key = "seasons") {
                    SeasonPicker(
                        seasons = state.seasons,
                        selected = state.season,
                        onSelect = { onAction(IdentifyAction.ChooseSeason(it)) },
                    )
                }
                itemsIndexed(state.episodes, key = { _, it -> "episode-${it.number}" }) { index, episode ->
                    EpisodeRow(
                        episode = episode,
                        index = index,
                        count = state.episodes.size,
                        isCurrent = episode.number == state.episode,
                        isWatched = false,
                        isMarked = false,
                        onClick = { onAction(IdentifyAction.ChooseEpisode(episode.number)) },
                    )
                }
            }
            val message = when {
                state.hasFailed -> R.string.mpris_catalog_failed
                state.hasNoResults -> R.string.mpris_catalog_no_results
                else -> null
            }
            if (message != null) {
                item(key = "message") {
                    Text(
                        text = stringResource(message),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpacingTokens.md),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
