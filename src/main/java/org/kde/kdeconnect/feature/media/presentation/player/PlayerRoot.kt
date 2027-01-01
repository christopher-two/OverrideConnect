/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.theme.CoverTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.ui.input.VolumeKeyEffect
import org.kde.kdeconnect.core.ui.transition.playerContainerKey
import org.kde.kdeconnect.core.ui.transition.sharedPlayerBounds
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogViewModel
import org.kde.kdeconnect.feature.media.presentation.catalog.components.FilmPanel
import org.kde.kdeconnect.feature.media.presentation.format.filmShareText
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyRoot
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsAction
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsViewModel
import org.kde.kdeconnect.feature.media.presentation.outputs.AudioOutputsRoot
import org.kde.kdeconnect.feature.media.presentation.player.sheets.PlayerSheetHost
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Over this width the sheets come from the side. */
private val SideSheetMinWidth = 600.dp

/**
 * The player, which takes the whole window.
 *
 * @param settings what its settings sheet shows
 */
@Composable
fun PlayerRoot(
    deviceId: String,
    playerName: String,
    onClose: () -> Unit,
    settings: @Composable () -> Unit,
    viewModel: PlayerViewModel = koinViewModel { parametersOf(deviceId, playerName) },
    catalogViewModel: CatalogViewModel = koinViewModel { parametersOf(deviceId) },
    lyricsViewModel: LyricsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val catalog by catalogViewModel.state.collectAsStateWithLifecycle()
    val lyrics by lyricsViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                PlayerEvent.Close -> currentOnClose()
                is PlayerEvent.OpenUrl ->
                    if (context.openPage(event.url)) viewModel.onAction(PlayerAction.PauseThere)
            }
        }
    }
    LaunchedEffect(state.catalogQuery) { catalogViewModel.onAction(CatalogAction.Watch(state.catalogQuery)) }
    LaunchedEffect(state.song) { lyricsViewModel.onAction(LyricsAction.Listen(state.song)) }
    // Also cleared when the player goes away inside an activity that stays
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(PlayerAction.SetOnScreen(true))
        onPauseOrDispose { viewModel.onAction(PlayerAction.SetOnScreen(false)) }
    }
    val onVolumeKey: (Boolean) -> Unit = { viewModel.onAction(PlayerAction.PressVolumeKey(it)) }
    VolumeKeyEffect { onVolumeKey(it.isUp) }

    // The theme grows from the poster when there is one, as the computer's picture may be a logo
    val seed = (catalog.color ?: state.coverColor)?.let(::Color) ?: MaterialTheme.colorScheme.primary
    CoverTheme(seed = seed, black = state.isCinema) {
        BoxWithConstraints(
            Modifier
                .sharedPlayerBounds(playerContainerKey(deviceId), ShapeTokens.expressive)
                .fillMaxSize()
        ) {
            val hasSideSheets = maxWidth >= SideSheetMinWidth
            val identifying = catalog.identifying
            if (identifying != null && !state.isCinema) {
                IdentifyRoot(
                    start = identifying,
                    onClose = { catalogViewModel.onAction(CatalogAction.StopIdentifying) },
                )
            } else {
                PlayerScreen(
                    state = state,
                    catalog = catalog,
                    lyrics = lyrics,
                    onAction = viewModel::onAction,
                    onCatalogAction = catalogViewModel::onAction,
                    onLyricsAction = lyricsViewModel::onAction,
                    onBack = onClose,
                    onShare = context::shareText,
                    // While a side sheet covers it, screen readers shouldn't wander behind
                    modifier = if (hasSideSheets && state.sheet != null) Modifier.clearAndSetSemantics {} else Modifier,
                )
            }
            PlayerSheetHost(
                sheet = state.sheet,
                isFromSide = hasSideSheets,
                onDismiss = { viewModel.onAction(PlayerAction.CloseSheet) },
                onVolumeKey = onVolumeKey,
            ) { sheet ->
                when (sheet) {
                    PlayerSheet.Outputs -> AudioOutputsRoot(deviceId, Modifier.fillMaxWidth())
                    PlayerSheet.Settings -> settings()
                    PlayerSheet.Film -> catalog.openFilm?.let { recommended ->
                        val openThere = {
                            catalogViewModel.onAction(CatalogAction.OpenPageThere(recommended.film))
                            viewModel.onAction(PlayerAction.CloseSheet)
                        }
                        FilmPanel(
                            recommended = recommended,
                            onOpenThere = openThere.takeIf { state.remote?.canOpenPages == true },
                            onShare = { context.shareText(filmShareText(recommended.film)) },
                        )
                    }
                }
            }
        }
    }
}
