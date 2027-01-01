/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons

private val MenuItemMinWidth = 196.dp

private val MenuWindowMargin = 8.dp

// Long lists (for instance many media players) scroll instead of leaving the screen
private val MenuMaxHeight = 400.dp

/** The app's dropdown menu: the Material 3 Expressive popup with its rounded group of items. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<KdeMenuItem>,
) {
    val margin = with(LocalDensity.current) { MenuWindowMargin.roundToPx() }
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        popupPositionProvider = remember(margin) { CenteredMenuPosition(margin) },
    ) {
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(index = 0, count = 1),
            // Like the other floating surfaces, so it stands out from the tinted screen background
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .heightIn(max = MenuMaxHeight)
                .verticalScroll(rememberScrollState()),
        ) {
            items.forEachIndexed { index, item ->
                val modifier = Modifier.widthIn(min = MenuItemMinWidth)
                if (item.selected == null) {
                    DropdownMenuItem(
                        onClick = item.onClick,
                        text = { Text(item.text) },
                        shape = MenuDefaults.itemShape(index, items.size).shape,
                        modifier = modifier,
                    )
                } else {
                    SelectableDropdownMenuItem(
                        selected = item.selected,
                        onClick = item.onClick,
                        text = { Text(item.text) },
                        shapes = MenuDefaults.itemShape(index, items.size),
                        modifier = modifier,
                        // Only the chosen item is filled; the rest show the group's color
                        colors = MenuDefaults.selectableItemColors(containerColor = Color.Transparent),
                        selectedLeadingIcon = { Icon(AppIcons.Check, contentDescription = null) },
                    )
                }
            }
        }
    }
}
