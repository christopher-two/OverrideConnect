/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

/** @param hasPillEnds whether the row ends in two half circles */
@Composable
internal fun PlayerButtonRow(
    buttons: List<PlayerButton>,
    modifier: Modifier = Modifier,
    hasPillEnds: Boolean = false,
) {
    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
        buttons.forEachIndexed { index, button ->
            ToggleableButton(
                button = button,
                hasPillStart = hasPillEnds && index == 0,
                hasPillEnd = hasPillEnds && index == buttons.lastIndex,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

/** The ones that are turned on and off are pills that square off and fill in when they are on. */
@Composable
private fun ToggleableButton(
    button: PlayerButton,
    hasPillStart: Boolean,
    hasPillEnd: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val isOn = button.isChecked == true
    val radius by animateDpAsState(
        when (button.isChecked) {
            null -> 12.dp
            true -> 14.dp
            false -> 24.dp
        },
        bouncySpring(),
        label = "corner",
    )
    val inner = radius.coerceAtLeast(0.dp)
    val start = if (hasPillStart) PillRadius else inner
    val end = if (hasPillEnd) PillRadius else inner
    Surface(
        // Its radius moves, so it can't be one of the fixed ones
        shape = RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start),
        color = if (isOn) colors.primary else colors.surfaceContainer,
        contentColor = if (isOn) colors.onPrimary else colors.onSurface,
        modifier = modifier,
    ) {
        // The click is inside, as the surface's own one knows nothing of long presses
        Box(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    role = Role.Button,
                    onLongClickLabel = button.longClickLabel,
                    onLongClick = button.onLongClick,
                    onClick = button.onClick,
                )
                .semantics {
                    contentDescription = button.label
                    button.isChecked?.let { toggleableState = ToggleableState(it) }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(button.icon, contentDescription = null)
        }
    }
}

private val PillRadius = 26.dp
