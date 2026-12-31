/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect_tp.R

/** More episodes than this don't get a mark each. */
private const val MAX_MARKS = 30

@Composable
private fun Line(
    text: String,
    size: TextUnit,
    color: Color,
    weight: FontWeight = FontWeight.SemiBold,
    lines: Int = 1,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
) = Text(
    text,
    modifier = modifier,
    fontSize = size,
    lineHeight = size * 1.3f,
    fontWeight = weight,
    color = color,
    maxLines = lines,
    overflow = TextOverflow.Ellipsis,
    textAlign = align,
)

@Composable
internal fun episodeLine(info: MediaInfo.Series): String =
    stringResource(R.string.mpris_catalog_short_episode, info.season, info.episode) +
        info.current?.name?.takeIf { it.isNotEmpty() }?.let { " «$it»" }.orEmpty()

internal fun seriesMeta(info: MediaInfo.Series, after: String? = null): String = listOfNotNull(
    info.show.year,
    info.show.genre,
    after ?: info.current?.minutes?.let { "$it min" },
).joinToString(" · ")

internal fun filmMeta(film: Film): String = listOfNotNull(
    film.year,
    film.minutes?.let { if (it >= 60) "${it / 60} h ${it % 60} min" else "$it min" },
    film.genre,
    film.rating?.let { "★ %.1f".format(it) },
).joinToString(" · ")

/** The poster of the series with which episode this is, in the place of the video's picture. */
@Composable
internal fun SeriesHeader(info: MediaInfo.Series, posterWidth: Dp, posterModifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        RemoteImage(
            pictureUrl(info.show.image, 342),
            posterModifier.size(width = posterWidth, height = posterWidth * 1.5f).clip(RoundedCornerShape(22.dp)),
        )
        // Short screens have a smaller poster, and less room beside it
        val small = posterWidth < 120.dp
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (small) 4.dp else 10.dp)) {
            Line(info.show.name, if (small) 20.sp else 27.sp, colors.onSurface, FontWeight.ExtraBold, lines = if (small) 1 else 2)
            Box(
                Modifier
                    .background(colors.secondaryContainer, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Line(
                    stringResource(R.string.mpris_catalog_episode, info.season, info.episode),
                    12.sp, colors.onSecondaryContainer, FontWeight.ExtraBold,
                )
            }
            info.current?.name?.let { Line(it, 16.sp, colors.onSurface, FontWeight.Bold, lines = if (small) 1 else 2) }
            Line(seriesMeta(info), 13.sp, colors.onSurfaceVariant)
        }
    }
}

/** How many episodes are still to watch, with a mark for each one of the season. */
@Composable
internal fun RemainingCard(info: MediaInfo.Series, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (inSeason, inSeries) = remainingEpisodes(info.show, info.season, info.episode)
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.primaryContainer, RoundedCornerShape(28.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Line(stringResource(R.string.mpris_catalog_left).uppercase(), 12.sp, colors.onPrimaryContainer, FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                inSeason.toString(),
                fontSize = 38.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Black,
                color = colors.onPrimaryContainer,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                stringResource(R.string.mpris_catalog_left_detail, inSeries),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer,
                modifier = Modifier.alignByBaseline(),
            )
        }
        if (info.episodes.size <= MAX_MARKS) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().height(12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (episode in info.episodes) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(if (episode.number == info.episode) 12.dp else 8.dp)
                            .background(
                                when {
                                    episode.number < info.episode -> colors.onPrimaryContainer
                                    episode.number == info.episode -> colors.primary
                                    else -> colors.onPrimaryContainer.copy(alpha = 0.28f)
                                },
                                RoundedCornerShape(50),
                            )
                    )
                }
            }
        }
    }
}

/** The episode after this one. When the user chose this one by hand, a tap moves on to it. */
@Composable
internal fun NextEpisodeCard(info: MediaInfo.Series, onAdvance: (() -> Unit)?) {
    val next = info.next ?: return
    val colors = MaterialTheme.colorScheme
    val advance = stringResource(R.string.mpris_catalog_advance)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceContainer)
            .then(if (onAdvance == null) Modifier else Modifier.clickable(onClickLabel = advance, onClick = onAdvance))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RemoteImage(
            pictureUrl(next.still ?: info.show.image, 300),
            Modifier.size(width = 104.dp, height = 60.dp).clip(RoundedCornerShape(14.dp)),
        )
        Column(Modifier.weight(1f)) {
            Line(
                stringResource(R.string.mpris_catalog_next, next.number).uppercase(),
                11.sp, colors.primary, FontWeight.ExtraBold,
            )
            Line(next.name, 16.sp, colors.onSurface, FontWeight.Bold)
            next.minutes?.let { Line("$it min", 12.sp, colors.onSurfaceVariant) }
        }
        if (onAdvance != null) Icon(AppIcons.ChevronRight, null, tint = colors.onSurfaceVariant)
    }
}

/** The way to correct what was recognized, next to where the data comes from. */
@Composable
internal fun CorrectionRow(text: String, onClick: () -> Unit, sourced: Boolean = true) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(text, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.weight(1f))
        if (sourced) Line(stringResource(R.string.mpris_catalog_source), 11.sp, MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * The wide picture of a film, fading into the screen at both ends so that the bar over it and the
 * name under it stay readable.
 */
@Composable
internal fun FilmBackdrop(film: Film, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier) {
        RemoteImage(pictureUrl(film.backdrop ?: film.image, 780), Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to colors.surface.copy(alpha = 0.6f),
                    0.3f to Color.Transparent,
                    0.55f to Color.Transparent,
                    1f to colors.surface,
                )
            )
        )
        Line(
            film.name, 30.sp, colors.onSurface, FontWeight.Black, lines = 2,
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp),
        )
    }
}

@Composable
internal fun FilmSummary(film: Film, withMeta: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (withMeta) Line(filmMeta(film), 13.sp, colors.onSurfaceVariant, FontWeight.Bold)
        if (film.overview.isNotEmpty()) Line(film.overview, 14.sp, colors.onSurface, FontWeight.Medium, lines = 3)
    }
}

/** Films like the one that is on. */
@Composable
internal fun RecommendedRow(films: List<Film>, onOpen: (Film) -> Unit) {
    if (films.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Line(stringResource(R.string.mpris_catalog_recommended), 17.sp, colors.onSurface, FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Line(stringResource(R.string.mpris_catalog_recommended_why), 11.sp, colors.onSurfaceVariant)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (film in films) {
                Column(
                    Modifier
                        .width(98.dp)
                        // Rounder at the bottom, the corner would cut into the year
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                        .clickable { onOpen(film) }
                        .semantics(mergeDescendants = true) { contentDescription = film.name }
                ) {
                    RemoteImage(
                        pictureUrl(film.image, 185),
                        Modifier.size(width = 98.dp, height = 122.dp).clip(RoundedCornerShape(18.dp)),
                    )
                    Line(film.name, 12.sp, colors.onSurface, FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    film.year?.let { Line(it, 11.sp, colors.onSurfaceVariant) }
                }
            }
        }
    }
}

/** A row of an episode list, joined with its neighbours. */
@Composable
internal fun EpisodeRow(
    episode: Episode,
    index: Int,
    count: Int,
    current: Boolean,
    watched: Boolean,
    onClick: (() -> Unit)? = null,
    /** Whether the current one is labelled as the one being watched. */
    marked: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val content = if (current) colors.onSecondaryContainer else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .clip(segmentShape(index, count))
            .background(if (current) colors.secondaryContainer else colors.surfaceContainer)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Line(episode.number.toString(), 19.sp, colors.primary, FontWeight.Black, modifier = Modifier.width(28.dp))
        Column(Modifier.weight(1f)) {
            Line(episode.name, 15.sp, content, FontWeight.Bold)
            episode.minutes?.let { Line("$it min", 12.sp, colors.onSurfaceVariant) }
        }
        if (watched) Icon(AppIcons.Check, stringResource(R.string.mpris_catalog_watched), Modifier.size(20.dp), tint = colors.primary)
        if (current && marked) Line(stringResource(R.string.mpris_catalog_watching).uppercase(), 11.sp, colors.primary, FontWeight.ExtraBold)
    }
}
