/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.DropdownMenuPopupPositionProvider
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

private val MenuItemMinWidth = 196.dp

private val MenuWindowMargin = 8.dp

// Long lists (for instance many media players) scroll instead of leaving the screen
private val MenuMaxHeight = 400.dp

/** One entry of a [KdeDropdownMenu]. [selected] is only set in menus that pick one of several values. */
data class KdeMenuItem(
    val text: String,
    val selected: Boolean? = null,
    val onClick: () -> Unit,
)

/**
 * Centres a menu on whatever opens it, moving it only as far as needed to stay inside the window.
 * It opens downwards, or upwards when there is no room below.
 */
internal class CenteredMenuPosition(private val margin: Int) : DropdownMenuPopupPositionProvider {
    override var transformOrigin by mutableStateOf(TransformOrigin(0.5f, 0f))
        private set

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - margin).coerceAtLeast(margin)
        val x = (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(margin, maxX)
        val fitsBelow = anchorBounds.bottom + popupContentSize.height <= windowSize.height - margin
        val y = if (fitsBelow) {
            anchorBounds.bottom
        } else {
            (anchorBounds.top - popupContentSize.height).coerceAtLeast(margin)
        }
        // The opening animation grows from the point that faces the anchor
        val pivotX = (anchorBounds.center.x - x) / popupContentSize.width.coerceAtLeast(1).toFloat()
        transformOrigin = TransformOrigin(pivotX.coerceIn(0f, 1f), if (fitsBelow) 0f else 1f)
        return IntOffset(x, y)
    }
}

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

/**
 * A "three dots" button for the actions of a [KdeTopAppBar]. Choosing an item closes the menu.
 */
@Composable
fun KdeOverflowMenu(items: List<KdeMenuItem>) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(AppIcons.MoreVert, stringResource(R.string.overflow_menu))
        }
        KdeDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items.map { item ->
                item.copy(onClick = {
                    expanded = false
                    item.onClick()
                })
            },
        )
    }
}
