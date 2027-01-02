/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.sheets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.player.PlayerSheet

/**
 * Shows [sheet] over the player, from the side if there is room for it or else from the bottom.
 *
 * @param onVolumeKey the sheet takes the keys from the screen, so it has to pass them on
 */
@Composable
internal fun PlayerSheetHost(
    sheet: PlayerSheet?,
    isFromSide: Boolean,
    onDismiss: () -> Unit,
    onVolumeKey: (isUp: Boolean) -> Unit,
    content: @Composable (PlayerSheet) -> Unit,
) {
    if (isFromSide) {
        // Remembers what it showed, so that it can slide away with its content
        var last by remember { mutableStateOf(PlayerSheet.Settings) }
        val shown = sheet ?: last
        SideEffect { last = shown }
        PlayerSideSheet(isVisible = sheet != null, title = titleOf(shown), onDismiss = onDismiss) { content(shown) }
    } else if (sheet != null) {
        PlayerBottomSheet(
            // The one of a film starts with its own name
            title = if (sheet == PlayerSheet.Film) "" else titleOf(sheet),
            onDismiss = onDismiss,
            onVolumeKey = onVolumeKey,
        ) { content(sheet) }
    }
}

@Composable
private fun titleOf(sheet: PlayerSheet): String = stringResource(
    when (sheet) {
        PlayerSheet.Outputs -> R.string.mpris_tab_volume
        PlayerSheet.Settings -> UiR.string.pref_plugin_mpris
        PlayerSheet.Film -> R.string.mpris_catalog_recommended
    }
)
