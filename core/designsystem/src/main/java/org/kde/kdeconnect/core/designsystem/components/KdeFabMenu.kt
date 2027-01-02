/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.components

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.R
import org.kde.kdeconnect.core.designsystem.icons.AppIcons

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
