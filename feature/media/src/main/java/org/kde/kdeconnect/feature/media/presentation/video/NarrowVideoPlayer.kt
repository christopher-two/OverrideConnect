/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogState
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogConsent
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CorrectionRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.FilmBackdrop
import org.kde.kdeconnect.feature.media.presentation.catalog.components.FilmSummary
import org.kde.kdeconnect.feature.media.presentation.catalog.components.IdentifyRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.NextEpisodeCard
import org.kde.kdeconnect.feature.media.presentation.catalog.components.RecommendedRow
import org.kde.kdeconnect.feature.media.presentation.catalog.components.RemainingCard
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.components.GestureHint
import org.kde.kdeconnect.feature.media.presentation.video.components.SeriesPicture
import org.kde.kdeconnect.feature.media.presentation.video.components.TimeTiles
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoButtons
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoFrame
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoHeading
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoSeekBar
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoStage
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoTransport
import org.kde.kdeconnect.feature.media.presentation.video.components.VideoVolume

/** Everything in one column. Short windows get smaller parts, so that the controls don't end up below the fold. */
@Composable
internal fun NarrowVideoPlayer(
    video: VideoUi,
    catalog: CatalogState,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
    height: Dp,
    topInset: Dp,
    scroll: ScrollState,
    pictureModifier: Modifier,
) {
    val isCompact = height < 720.dp
    val gap = if (isCompact) SpacingTokens.sm else 12.dp
    val info = catalog.info
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // A film's picture goes from side to side and up behind the bar
        if (info is MediaInfo.Movie) {
            VideoStage(
                video = video,
                position = position,
                onAction = onAction,
                isFramed = false,
                modifier = pictureModifier
                    .fillMaxWidth()
                    .height(topInset + if (isCompact) 140.dp else 230.dp),
            ) { FilmBackdrop(info.film, Modifier.fillMaxSize()) }
        }
        val edge = if (isCompact) SpacingTokens.xs else SpacingTokens.sm
        Column(
            Modifier
                .padding(horizontal = SpacingTokens.md)
                .padding(top = if (info is MediaInfo.Movie) gap else topInset + edge, bottom = edge)
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            when (info) {
                is MediaInfo.Series -> {
                    SeriesPicture(video, position, onAction, info, if (isCompact) 92.dp else 124.dp, pictureModifier)
                    RemainingCard(info)
                }
                is MediaInfo.Movie -> FilmSummary(info.film)
                null -> {
                    val pictureHeight = height * if (isCompact) 0.34f else 0.42f
                    VideoFrame(video, position, onAction, pictureHeight, 24.dp, pictureModifier)
                    VideoHeading(
                        video = video,
                        style = with(MaterialTheme.typography) { if (isCompact) titleLarge else headlineSmall },
                    )
                }
            }
            if (catalog.lookup == CatalogLookup.Ask) {
                CatalogConsent(onAnswer = { onCatalogAction(CatalogAction.SetConsent(it)) })
            } else {
                NarrowControls(video, catalog, position, onAction, onCatalogAction, isCompact)
            }
        }
    }
}

@Composable
private fun NarrowControls(
    video: VideoUi,
    catalog: CatalogState,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
    isCompact: Boolean,
) {
    val info = catalog.info
    // A series says what is left in episodes, above
    if (info !is MediaInfo.Series) {
        TimeTiles(
            video = video,
            position = position,
            height = if (isCompact) 64.dp else 80.dp,
            style = with(MaterialTheme.typography) { if (isCompact) titleLarge else headlineMedium },
        )
    }
    VideoSeekBar(video, position, onAction)
    VideoTransport(video, onAction, Modifier.height(if (isCompact) 64.dp else 88.dp))
    VideoButtons(video, onAction)
    if (info is MediaInfo.Series) {
        NextEpisodeCard(
            info = info,
            onAdvance = { onCatalogAction(CatalogAction.MoveToEpisode(info.episode + 1)) }
                .takeIf { info.isChosenByHand },
        )
        CorrectionRow(stringResource(R.string.mpris_catalog_wrong_episode), onCatalogAction)
    }
    VideoVolume(video, onAction)
    if (info is MediaInfo.Movie) {
        RecommendedRow(info.recommended, onOpen = { onCatalogAction(CatalogAction.OpenFilm(it)) })
        CorrectionRow(stringResource(R.string.mpris_catalog_wrong_film), onCatalogAction)
    }
    if (info == null && !isCompact) GestureHint(video)
    if (catalog.lookup is CatalogLookup.Identify) IdentifyRow(onCatalogAction)
}
