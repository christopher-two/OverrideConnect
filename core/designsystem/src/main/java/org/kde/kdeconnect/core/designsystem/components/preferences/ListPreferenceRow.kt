/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.components.preferences

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun ListPreferenceRow(
    title: String,
    entries: List<String>,
    values: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: ImageVector? = null,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedIndex = values.indexOf(value)
    val displaySummary = summary ?: entries.getOrNull(selectedIndex) ?: value

    PreferenceRow(
        title = title,
        summary = displaySummary,
        modifier = modifier,
        icon = icon,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        ChoiceDialog(
            title = title,
            entries = entries,
            selectedIndex = selectedIndex,
            onSelect = { index -> values.getOrNull(index)?.let(onValueChange) },
            onDismiss = { showDialog = false },
        )
    }
}
