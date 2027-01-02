/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.R
import org.kde.kdeconnect.core.designsystem.icons.AppIcons

/**
 * A "three dots" button for the actions of a [KdeTopAppBar]. Choosing an item closes the menu.
 */
@Composable
fun KdeOverflowMenu(items: List<KdeMenuItem>) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        KdeTopBarIconButton(
            icon = AppIcons.MoreVert,
            contentDescription = stringResource(R.string.overflow_menu),
            onClick = { expanded = true },
        )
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
