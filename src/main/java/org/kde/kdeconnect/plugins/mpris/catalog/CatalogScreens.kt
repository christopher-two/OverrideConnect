/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException
import kotlinx.coroutines.delay
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect_tp.R

private const val MAX_RESULTS = 5

/** Runs [block], or returns null when the service fails or answers something unexpected. */
private suspend fun <T> attempt(block: suspend () -> T): T? = try {
    block()
} catch (e: IOException) {
    Log.w("Catalog", "Could not reach the film service", e)
    null
} catch (e: IllegalArgumentException) {
    Log.w("Catalog", "Unexpected answer from the film service", e)
    null
}

/** Asks whether titles may be sent to be looked up, saying what for and to whom. */
@Composable
internal fun ConsentCard(onEnable: () -> Unit, onNotNow: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainer, RoundedCornerShape(32.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(56.dp).background(colors.primaryContainer, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Info, null, Modifier.size(30.dp), tint = colors.onPrimaryContainer)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.mpris_catalog_consent_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.mpris_catalog_consent_text),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = onEnable, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.mpris_catalog_enable), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onNotNow) {
                Text(stringResource(R.string.mpris_catalog_not_now), fontWeight = FontWeight.ExtraBold)
            }
        }
        Text(
            stringResource(R.string.tmdb_notice),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** A recommended film, with what can be done about it. [because] is the film being watched. */
@Composable
internal fun FilmSheet(
    film: Film,
    because: String,
    onOpenOnComputer: (() -> Unit)?,
    onShare: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // The list of recommendations says little about each one, its own page says the rest
    var details by remember(film.id) { mutableStateOf(film) }
    LaunchedEffect(film.id) { attempt { tmdb.film(film.id) }?.let { details = it } }

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RemoteImage(
                pictureUrl(details.image, 342),
                Modifier.size(width = 118.dp, height = 176.dp).clip(RoundedCornerShape(20.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(details.name, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, color = colors.onSurface)
                Text(
                    filmMeta(details.copy(rating = null)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                )
                details.rating?.let {
                    Text(
                        "★ %.1f".format(it),
                        modifier = Modifier
                            .background(colors.secondaryContainer, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSecondaryContainer,
                    )
                }
                Text(
                    stringResource(R.string.mpris_catalog_because, because),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primary,
                )
            }
        }
        if (details.overview.isNotEmpty()) {
            Text(details.overview, fontSize = 15.sp, lineHeight = 21.sp, color = colors.onSurface)
        }
        Spacer(Modifier.height(8.dp))
        if (onOpenOnComputer != null) {
            Button(onClick = onOpenOnComputer, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Icon(AppIcons.Laptop, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.mpris_catalog_open_on_computer), fontWeight = FontWeight.ExtraBold)
            }
        }
        Button(
            onClick = onShare,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.filledTonalButtonColors(),
        ) {
            Icon(AppIcons.Share, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.share), fontWeight = FontWeight.ExtraBold)
        }
        if (onOpenOnComputer != null) {
            Text(
                stringResource(R.string.mpris_catalog_open_note),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** What the search for a film or series starts from. */
internal data class PickStart(val query: String, val series: Int?, val season: Int, val episode: Int)

internal fun pickStart(guess: MediaGuess, info: MediaInfo?): PickStart = when {
    info is MediaInfo.Series -> PickStart(info.show.name, info.show.id, info.season, info.episode)
    info is MediaInfo.Movie -> PickStart(info.film.name, null, 0, 0)
    guess is MediaGuess.Episode -> PickStart(guess.show, null, guess.season, guess.episode)
    guess is MediaGuess.Film -> PickStart(guess.name, null, 0, 0)
    guess is MediaGuess.Title -> PickStart(guess.name, null, 0, 0)
    else -> PickStart("", null, 0, 0)
}

/**
 * The whole screen for saying what is being watched: a film, or a series and its episode. [site] is
 * what the player says when that is all it says.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PickScreen(
    start: PickStart,
    site: String?,
    onDismiss: () -> Unit,
    onPick: (Pick) -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    val allowed = CatalogStore.version.let { remember(it) { CatalogStore.allowed(context) } }

    var query by rememberSaveable { mutableStateOf(start.query) }
    var results by remember { mutableStateOf<List<Found>>(emptyList()) }
    var searched by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<Found?>(null) }
    var show by remember { mutableStateOf<Show?>(null) }
    var season by rememberSaveable { mutableIntStateOf(start.season) }
    var episodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var episode by rememberSaveable { mutableIntStateOf(start.episode) }

    BackHandler(onBack = onDismiss)

    // New results start at the top: the list would otherwise stay on whatever it was showing
    val list = rememberLazyListState()
    LaunchedEffect(results, show?.id) { list.scrollToItem(0) }

    LaunchedEffect(query, allowed) {
        if (allowed != true || query.isBlank()) {
            results = emptyList()
            searched = null
            return@LaunchedEffect
        }
        delay(400)
        val found = attempt { tmdb.search(query.trim()) }
        failed = found == null
        results = found.orEmpty().take(MAX_RESULTS)
        searched = query
        // What was recognized comes already chosen
        if (chosen == null) chosen = results.firstOrNull { it.isSeries && it.id == start.series }
    }
    LaunchedEffect(chosen) {
        show = null
        episodes = emptyList()
        val series = chosen?.takeIf { it.isSeries } ?: return@LaunchedEffect
        val loaded = attempt { tmdb.show(series.id) }
        failed = loaded == null
        show = loaded
        if (loaded != null && loaded.seasons.none { it.number == season }) {
            season = loaded.seasons.firstOrNull { it.number > 0 }?.number ?: loaded.seasons.firstOrNull()?.number ?: 0
            episode = 0
        }
    }
    LaunchedEffect(show?.id, season) {
        episodes = emptyList()
        val series = show ?: return@LaunchedEffect
        val loaded = attempt { tmdb.episodes(series.id, season) }
        failed = loaded == null
        episodes = loaded.orEmpty()
    }

    Box(Modifier.fillMaxSize().background(colors.surface), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledIconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = colors.surfaceContainer,
                        contentColor = colors.onSurface,
                    ),
                ) {
                    Icon(AppIcons.Close, stringResource(R.string.close))
                }
                Text(
                    stringResource(R.string.mpris_catalog_identify),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSurface,
                )
            }
            if (allowed != true) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ConsentCard(
                        onEnable = { CatalogStore.allow(context, true) },
                        onNotNow = {
                            CatalogStore.allow(context, false)
                            onDismiss()
                        },
                    )
                }
                return@Column
            }
            Text(
                if (site != null) stringResource(R.string.mpris_catalog_identify_site, site)
                else stringResource(R.string.mpris_catalog_identify_hint),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
            )
            TextField(
                value = query,
                onValueChange = {
                    query = it
                    chosen = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.mpris_catalog_search)) },
                leadingIcon = { Icon(AppIcons.Search, null) },
                shape = TextFieldDefaults.shape,
            )
            LazyColumn(Modifier.weight(1f), state = list, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // The chosen one stays alone once its episodes are listed, to leave them room
                val shown = if (show != null) listOfNotNull(chosen) else results
                itemsIndexed(shown, key = { _, it -> "${it.isSeries}-${it.id}" }) { index, result ->
                    ResultRow(
                        result = result,
                        seasons = show?.takeIf { it.id == result.id && result.isSeries }
                            ?.seasons?.count { it.number > 0 },
                        selected = result == chosen,
                        index = index,
                        count = shown.size,
                        onClick = {
                            // The keyboard would cover the episodes
                            focus.clearFocus()
                            chosen = if (chosen == result) null else result
                        },
                    )
                }
                val series = show
                if (series != null) {
                    item(key = "seasons") {
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (option in series.seasons.filter { it.number > 0 }) {
                                ToggleButton(
                                    checked = option.number == season,
                                    onCheckedChange = {
                                        if (option.number != season) {
                                            season = option.number
                                            episode = 0
                                        }
                                    },
                                ) {
                                    Text(stringResource(R.string.mpris_catalog_season, option.number), fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                    itemsIndexed(episodes, key = { _, it -> "episode-${it.number}" }) { index, option ->
                        EpisodeRow(
                            episode = option,
                            index = index,
                            count = episodes.size,
                            current = option.number == episode,
                            watched = false,
                            onClick = { episode = option.number },
                            marked = false,
                        )
                    }
                }
                item(key = "status") {
                    val message = when {
                        failed -> stringResource(R.string.mpris_catalog_failed)
                        results.isEmpty() && searched == query && query.isNotBlank() ->
                            stringResource(R.string.mpris_catalog_no_results)
                        else -> null
                    }
                    if (message != null) {
                        Text(
                            message,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            val picked = chosen
            Button(
                onClick = {
                    if (picked != null) {
                        onPick(
                            if (picked.isSeries) Pick(true, picked.id, season, episode) else Pick(false, picked.id)
                        )
                    }
                },
                enabled = picked != null && (!picked.isSeries || episodes.any { it.number == episode }),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(
                    stringResource(
                        if (picked?.isSeries == false) R.string.mpris_catalog_use_film
                        else R.string.mpris_catalog_use_episode
                    ),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                stringResource(R.string.mpris_catalog_source),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ResultRow(result: Found, seasons: Int?, selected: Boolean, index: Int, count: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimaryContainer else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .clip(segmentShape(index, count))
            .background(if (selected) colors.primaryContainer else colors.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RemoteImage(
            pictureUrl(result.image, 154),
            Modifier.size(width = 38.dp, height = 56.dp).clip(RoundedCornerShape(8.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                result.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(
                    stringResource(if (result.isSeries) R.string.mpris_catalog_series else R.string.mpris_catalog_film),
                    result.year,
                    seasons?.let { stringResource(R.string.mpris_catalog_seasons, it) },
                ).joinToString(" · "),
                fontSize = 12.sp,
                color = content,
            )
        }
        if (selected) Icon(AppIcons.Check, null, tint = content)
    }
}
