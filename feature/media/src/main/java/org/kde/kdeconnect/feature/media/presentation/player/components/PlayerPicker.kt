/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeDropdownMenu
import org.kde.kdeconnect.core.designsystem.components.KdeMenuItem
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.media.R

/**
 * The chosen player, in the middle of the top bar: its name jumps to the next one, and the arrow
 * beside it lists them all.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerPicker(
    names: List<String>,
    selectedName: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (names.isEmpty()) return
    var isMenuOpen by remember { mutableStateOf(false) }
    val turn by animateFloatAsState(if (isMenuOpen) 180f else 0f, label = "chevron")
    val chooseLabel = stringResource(R.string.mpris_choose_player)
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.TonalLeadingButton(
                    onClick = {
                        // With nothing else to jump to, the list is shown instead
                        if (names.size > 1) {
                            onSelect(names[(names.indexOf(selectedName) + 1) % names.size])
                        } else {
                            isMenuOpen = true
                        }
                    },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(
                        text = selectedName.ifEmpty { names.first() },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            trailingButton = {
                SplitButtonDefaults.TonalTrailingButton(
                    checked = isMenuOpen,
                    onCheckedChange = { isMenuOpen = it },
                    modifier = Modifier
                        .height(48.dp)
                        .semantics { contentDescription = chooseLabel },
                ) {
                    Icon(
                        imageVector = AppIcons.ChevronDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(SplitButtonDefaults.TrailingIconSize)
                            .graphicsLayer { rotationZ = turn },
                    )
                }
            },
        )
        KdeDropdownMenu(
            expanded = isMenuOpen,
            onDismissRequest = { isMenuOpen = false },
            items = names.map { name ->
                KdeMenuItem(name, selected = name == selectedName) {
                    onSelect(name)
                    isMenuOpen = false
                }
            },
        )
    }
}
