/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.guess.isMusicApp
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.PlayerSheet
import org.kde.kdeconnect.feature.media.presentation.player.PlayerState
import org.kde.kdeconnect.feature.navigation.R as NavigationR

/**
 * @param pickerShift how far from the middle the player picker goes, in dp
 * @param scrolled how much is scrolled under the bar, in pixels. Only for videos, whose glow goes on behind it
 * @param isTextBelow whether what scrolls is text, which the bar has to cover at once
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerTopBar(
    state: PlayerState,
    onAction: (PlayerAction) -> Unit,
    onBack: () -> Unit,
    pickerShift: Float,
    scrolled: () -> Int,
    isTextBelow: Boolean,
) {
    val surface = MaterialTheme.colorScheme.surface
    val barColor = if (state.isVideo) surface.copy(alpha = 0f) else surface
    val shift by animateFloatAsState(
        if (state.isVideo) 0f else pickerShift,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "pickerShift",
    )
    CenterAlignedTopAppBar(
        title = {
            PlayerPicker(
                names = state.playerNames,
                selectedName = state.playerName,
                onSelect = { onAction(PlayerAction.SelectPlayer(it)) },
                modifier = Modifier.offset { IntOffset(shift.dp.roundToPx(), 0) },
            )
        },
        navigationIcon = { BackButton(onBack) },
        actions = { BarActions(state, onAction) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = barColor, scrolledContainerColor = barColor),
        modifier = if (!state.isVideo) {
            Modifier
        } else {
            Modifier.drawBehind {
                val amount = scrolled() / (if (isTextBelow) 8 else 32).dp.toPx()
                if (amount > 0f) {
                    drawRect(
                        Brush.verticalGradient(
                            0f to surface,
                            (if (isTextBelow) 0.85f else 0.6f) to surface.copy(alpha = if (isTextBelow) 1f else 0.85f),
                            1f to Color.Transparent,
                        ),
                        alpha = amount.coerceAtMost(1f),
                    )
                }
            }
        },
    )
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    FilledIconButton(
        onClick = onBack,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
            .padding(start = 12.dp)
            .size(48.dp),
    ) {
        Icon(AppIcons.ArrowBack, stringResource(UiR.string.navigate_up))
    }
}

@Composable
private fun BarActions(state: PlayerState, onAction: (PlayerAction) -> Unit) {
    val player = state.player
    val continueAction = ConnectedAction(AppIcons.Phonelink, stringResource(R.string.mpris_open_url)) {
        onAction(PlayerAction.ContinueHere)
    }
    val modeAction = ConnectedAction(
        icon = if (state.isVideo) AppIcons.MusicNote else AppIcons.Movie,
        label = stringResource(if (state.isVideo) R.string.mpris_music_mode else R.string.mpris_video_mode),
    ) { onAction(PlayerAction.SetVideoMode(!state.isVideo)) }
    val settingsAction = ConnectedAction(AppIcons.Settings, stringResource(NavigationR.string.settings)) {
        onAction(PlayerAction.OpenSheet(PlayerSheet.Settings))
    }
    ConnectedIconButtons(
        actions = listOfNotNull(
            // Videos have it among their own buttons
            continueAction.takeIf { !state.isVideo && player?.webUrl != null },
            // The guess can be wrong, so the mode can always be changed by hand
            modeAction.takeIf { player != null && (state.isVideo || !isMusicApp(player.name)) },
            settingsAction,
        ),
        buttonSize = DpSize(52.dp, 48.dp),
        modifier = Modifier.padding(end = 12.dp),
    )
}
