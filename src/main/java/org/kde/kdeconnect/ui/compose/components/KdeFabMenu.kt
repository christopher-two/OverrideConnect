/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect_tp.R

data class KdeFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val containerColor: Color? = null,
    val contentColor: Color? = null,
)

/**
 * Holds the items of the floating action menu so a screen can provide them while the menu itself
 * is rendered by the app-level overlay (next to the main navigation toolbar).
 */
class KdeFabMenuState {
    var items: List<KdeFabMenuItem> by mutableStateOf(emptyList())
}

/**
 * Medium toggle FAB that reveals [items] above it. The toggle is hoisted: the caller owns
 * [expanded] and collapses it through [KdeFabMenuScrim] or after an item is picked.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeFabMenu(
    items: List<KdeFabMenuItem>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    val scheme = MaterialTheme.colorScheme

    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange,
                containerSize = ToggleFloatingActionButtonDefaults.containerSizeMedium(),
                containerCornerRadius = ToggleFloatingActionButtonDefaults.containerCornerRadiusMedium(),
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = stringResource(R.string.overflow_menu),
                    // The container turns primary when open; keep the icon readable on it.
                    tint = lerp(scheme.onPrimaryContainer, scheme.onPrimary, checkedProgress),
                    modifier = Modifier
                        .size(ToggleFloatingActionButtonDefaults.iconSizeMedium()(checkedProgress))
                        .rotate(checkedProgress * 45f),
                )
            }
        },
    ) {
        items.forEach { item ->
            val containerColor = item.containerColor ?: scheme.primaryContainer
            val contentColor = item.contentColor ?: contentColorFor(containerColor)
            FloatingActionButtonMenuItem(
                onClick = {
                    onExpandedChange(false)
                    item.onClick()
                },
                text = { Text(text = item.label) },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                containerColor = containerColor,
                contentColor = contentColor,
            )
        }
    }
}

/**
 * Full-screen dimming layer shown while the FAB menu is open. Tapping it collapses the menu.
 * Must be placed in the overlay [BoxScope] below the navigation toolbar and the FAB.
 */
@Composable
fun BoxScope.KdeFabMenuScrim(
    expanded: Boolean,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160)),
        modifier = Modifier.matchParentSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
    }
}
