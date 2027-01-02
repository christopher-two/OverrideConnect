/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation.components

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.presenter.R
import org.kde.kdeconnect.feature.presenter.presentation.PresenterAction
import org.kde.kdeconnect.feature.presenter.presentation.TimerState

@Composable
fun PresentationTimer(timer: TimerState, onAction: (PresenterAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SpacingTokens.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = DateUtils.formatElapsedTime(timer.elapsedSeconds),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.displaySmall,
        )
        IconButton(onClick = { onAction(PresenterAction.ToggleTimer) }) {
            if (timer.isRunning) {
                Icon(AppIcons.Pause, stringResource(UiR.string.mpris_pause))
            } else {
                Icon(AppIcons.PlayArrow, stringResource(UiR.string.mpris_play))
            }
        }
        IconButton(onClick = { onAction(PresenterAction.ResetTimer) }) {
            Icon(AppIcons.Refresh, stringResource(R.string.presenter_reset_timer))
        }
        IconButton(onClick = { onAction(PresenterAction.HideTimer) }) {
            Icon(AppIcons.Close, stringResource(UiR.string.close))
        }
    }
}

@KdeThemePreviews
@Composable
private fun PresentationTimerPreview() {
    KdeTheme {
        PresentationTimer(timer = TimerState(isRunning = true, elapsedSeconds = 754), onAction = {})
    }
}
