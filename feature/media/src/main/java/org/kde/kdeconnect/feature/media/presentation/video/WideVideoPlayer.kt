/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogState
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogConsent
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CorrectionRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.EpisodeRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.FilmSummary
import org.kde.kdeconnect.feature.media.presentation.catalog.components.IdentifyRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.RecommendedRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.RemainingCard
import org.kde.kdeconnect.feature.media.presentation.catalog.components.rememberCatalogPicture
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.components.EndTimeTile
import org.kde.kdeconnect.feature.media.presentation.video.components.GestureHint
import org.kde.kdeconnect.feature.media.presentation.video.components.InfoRow
import org.kde.kdeconnect.feature.media.presentation.video.components.TimeLeftTile
import org.kde.kdeconnect.feature.media.presentation.video.components.TimeTiles
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoButtons
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoControlsRow
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoFrame
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoHeading
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoSeekBar
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoTransport
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoVolume

/** The picture on the left, and on the right what is known about it or else the controls. */
@Composable
internal fun WideVideoPlayer(
    video: VideoUi,
    catalog: CatalogState,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
    height: Dp,
    topInset: Dp,
    scroll: ScrollState,
    sideScroll: ScrollState,
    pictureModifier: Modifier,
) {
    val info = catalog.info
    val columnPadding = PaddingValues(top = topInset + SpacingTokens.md, bottom = SpacingTokens.md)
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = SpacingTokens.xl),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xl),
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scroll)
                .padding(columnPadding),
        ) {
            if (info == null) {
                VideoFrame(video, position, onAction, height - 232.dp, 32.dp, pictureModifier)
                Spacer(Modifier.height(SpacingTokens.lg))
                VideoHeading(video, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(SpacingTokens.md))
                VideoSeekBar(video, position, onAction)
                GestureHint(video)
            } else {
                val shown = video.copy(picture = video.picture ?: rememberCatalogPicture(info.stillPicture, 780))
                VideoFrame(shown, position, onAction, height - 264.dp, 32.dp, pictureModifier)
                Spacer(Modifier.height(20.dp))
                InfoRow(video, position, info, onAction)
                Spacer(Modifier.height(12.dp))
                VideoControlsRow(video, onAction)
            }
        }
        Column(
            Modifier
                .width(if (info == null) 360.dp else 384.dp)
                .fillMaxHeight()
                .verticalScroll(sideScroll)
                .padding(columnPadding),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.md),
        ) {
            when (info) {
                is MediaInfo.Series -> SeriesColumn(info, onCatalogAction)
                is MediaInfo.Movie -> {
                    TimeTiles(video, position, height = 80.dp, style = MaterialTheme.typography.headlineMedium)
                    // The rest about it is already beside its poster
                    FilmSummary(info.film, hasMeta = false)
                    RecommendedRow(info.recommended, onOpen = { onCatalogAction(CatalogAction.OpenFilm(it)) })
                    CorrectionRow(stringResource(R.string.mpris_catalog_wrong_film), onCatalogAction)
                }
                null -> ControlsColumn(video, catalog, position, onAction, onCatalogAction)
            }
        }
    }
}

/** What goes beside a video that nothing is known about. */
@Composable
private fun ControlsColumn(
    video: VideoUi,
    catalog: CatalogState,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
) {
    // There is room to ask without taking the controls away
    if (catalog.lookup == CatalogLookup.Ask) {
        CatalogConsent(onAnswer = { onCatalogAction(CatalogAction.SetConsent(it)) })
    } else if (video.lengthMs > 0) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
            val tile = Modifier
                .fillMaxWidth()
                .height(100.dp)
            val style = MaterialTheme.typography.displayMedium
            TimeLeftTile(video, position, style, segmentShape(0, 2), tile)
            EndTimeTile(video, position, style, segmentShape(1, 2), tile)
        }
    }
    VideoTransport(video, onAction, Modifier.height(112.dp))
    VideoButtons(video, onAction)
    VideoVolume(video, onAction)
    if (catalog.lookup is CatalogLookup.Identify) IdentifyRow(onCatalogAction)
}

/** What is left of a series and the episodes of the season. */
@Composable
private fun SeriesColumn(info: MediaInfo.Series, onCatalogAction: (CatalogAction) -> Unit) {
    RemainingCard(info)
    // Above the list, which in a long season would push it off the screen
    CorrectionRow(stringResource(R.string.mpris_catalog_wrong_episode), onCatalogAction)
    Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
        info.episodes.forEachIndexed { index, episode ->
            EpisodeRow(
                episode = episode,
                index = index,
                count = info.episodes.size,
                isCurrent = episode.number == info.episode,
                isWatched = episode.number < info.episode,
                isMarked = true,
                onClick = { onCatalogAction(CatalogAction.MoveToEpisode(episode.number)) }
                    .takeIf { info.isChosenByHand },
            )
        }
    }
}
