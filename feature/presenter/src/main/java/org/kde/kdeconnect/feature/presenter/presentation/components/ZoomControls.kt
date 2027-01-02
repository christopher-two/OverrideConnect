/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.presenter.R
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.presentation.PresenterAction

@Composable
fun ZoomControls(onAction: (PresenterAction) -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = SpacingTokens.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.presenter_zoom),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onClick = { onAction(PresenterAction.HideZoom) }) {
                Icon(AppIcons.Close, stringResource(UiR.string.close))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
        ) {
            ZoomButton(
                symbol = "−",
                description = stringResource(R.string.presenter_zoom_out),
                onClick = { onAction(PresenterAction.Press(PresenterKey.ZoomOut)) },
            )
            ZoomButton(
                symbol = "+",
                description = stringResource(R.string.presenter_zoom_in),
                onClick = { onAction(PresenterAction.Press(PresenterKey.ZoomIn)) },
            )
        }
    }
}

@Composable
private fun RowScope.ZoomButton(symbol: String, description: String, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            onClick()
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        },
        modifier = Modifier
            .weight(1f)
            .height(72.dp)
            .semantics { contentDescription = description },
        shape = ShapeTokens.standard,
        colors = ButtonDefaults.filledTonalButtonColors(),
    ) {
        Text(text = symbol, style = MaterialTheme.typography.displaySmall)
    }
}

@KdeThemePreviews
@Composable
private fun ZoomControlsPreview() {
    KdeTheme {
        ZoomControls(onAction = {})
    }
}
