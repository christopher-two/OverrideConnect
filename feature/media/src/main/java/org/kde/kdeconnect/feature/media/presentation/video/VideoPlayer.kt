/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogState
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.rememberPlaybackClock
import org.kde.kdeconnect.feature.media.presentation.player.layout.isWidePlayer

/**
 * The remote of a video: its picture, which takes gestures, the controls, and what is known about the film
 * or series. On wide screens it has two columns.
 */
@Composable
internal fun VideoPlayer(
    video: VideoUi,
    catalog: CatalogState,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
    paddingValues: PaddingValues,
    scroll: ScrollState,
    sideScroll: ScrollState,
    modifier: Modifier = Modifier,
    pictureModifier: Modifier = Modifier,
) {
    val direction = LocalLayoutDirection.current
    // The glow goes on behind the top bar
    val topInset = paddingValues.calculateTopPadding()
    val position = rememberPlaybackClock(video.position)
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .padding(
                start = paddingValues.calculateStartPadding(direction),
                end = paddingValues.calculateEndPadding(direction),
                bottom = paddingValues.calculateBottomPadding(),
            )
    ) {
        val height = maxHeight - topInset
        if (isWidePlayer(maxWidth.value, height.value)) {
            WideVideoPlayer(
                video, catalog, position, onAction, onCatalogAction, height, topInset, scroll, sideScroll,
                pictureModifier,
            )
        } else {
            NarrowVideoPlayer(
                video, catalog, position, onAction, onCatalogAction, height, topInset, scroll, pictureModifier,
            )
        }
    }
}
