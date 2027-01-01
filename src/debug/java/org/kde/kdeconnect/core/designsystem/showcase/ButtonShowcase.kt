/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.core.designsystem.components.KdeMenuItem
import org.kde.kdeconnect.core.designsystem.components.KdeOverflowMenu
import org.kde.kdeconnect.core.designsystem.components.KdeRowAction
import org.kde.kdeconnect.core.designsystem.components.KdeSwitch
import org.kde.kdeconnect.core.designsystem.components.KdeThickSlider
import org.kde.kdeconnect.core.designsystem.components.KdeToggleGroup
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

private const val INITIAL_SLIDER_VALUE = 0.6f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ButtonShowcase() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var level by rememberSaveable { mutableFloatStateOf(INITIAL_SLIDER_VALUE) }

    ShowcaseSection("Buttons and controls") {
        Column(
            modifier = Modifier.padding(horizontal = SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            listOf(true, false).forEach { enabled ->
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ButtonDefaults.LargeContainerHeight),
                    enabled = enabled,
                ) {
                    Text(
                        text = if (enabled) "Main action" else "Main action, disabled",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(onClick = {}) { Text("Tonal") }
                TextButton(onClick = {}) { Text("Text") }
                KdeRowAction(icon = AppIcons.ChevronRight)
                KdeOverflowMenu(
                    items = listOf(
                        KdeMenuItem(text = "Selected", selected = true) {},
                        KdeMenuItem(text = "Not selected", selected = false) {},
                    )
                )
            }
            KdeToggleGroup(
                options = listOf("One", "Two", "A much longer option"),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                KdeSwitch(checked = true, onCheckedChange = {})
                KdeSwitch(checked = false, onCheckedChange = {})
                KdeSwitch(checked = true, onCheckedChange = {}, enabled = false)
            }
            KdeThickSlider(
                value = level,
                onValueChange = { level = it },
                onValueChangeFinished = null,
                valueRange = 0f..1f,
                icon = AppIcons.Check,
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun ButtonShowcasePreview() {
    KdeTheme { ButtonShowcase() }
}
