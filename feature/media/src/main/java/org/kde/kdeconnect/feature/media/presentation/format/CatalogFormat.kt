/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo

@Composable
internal fun episodeLine(info: MediaInfo.Series): String =
    stringResource(R.string.mpris_catalog_short_episode, info.season, info.episode) +
        info.current?.name?.takeIf { it.isNotEmpty() }?.let { " «$it»" }.orEmpty()

@Composable
internal fun formatMinutes(minutes: Int): String =
    if (minutes >= MINUTES_PER_HOUR) {
        stringResource(R.string.mpris_catalog_hours, minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    } else {
        stringResource(R.string.mpris_catalog_minutes, minutes)
    }

/** @param ending takes the place of how long the episode is */
@Composable
internal fun seriesMeta(info: MediaInfo.Series, ending: String? = null): String = listOfNotNull(
    info.show.year,
    info.show.genre,
    ending ?: info.current?.minutes?.let { formatMinutes(it) },
).joinToString(" · ")

@Composable
internal fun filmMeta(film: Film, hasRating: Boolean = true): String = listOfNotNull(
    film.year,
    film.minutes?.let { formatMinutes(it) },
    film.genre,
    film.rating?.takeIf { hasRating }?.let { formatRating(it) },
).joinToString(" · ")

internal fun formatRating(rating: Double): String = "★ %.1f".format(rating)

private const val MINUTES_PER_HOUR = 60
