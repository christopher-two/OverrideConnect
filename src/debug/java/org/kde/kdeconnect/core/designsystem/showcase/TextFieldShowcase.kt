/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.core.designsystem.components.KdeTextField
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

@Composable
fun TextFieldShowcase() {
    var text by rememberSaveable { mutableStateOf("") }

    ShowcaseSection("Text fields") {
        Column(
            modifier = Modifier.padding(horizontal = SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            KdeTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Label",
                placeholder = "Placeholder",
            )
            KdeTextField(
                value = "Wrong value",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = "With an error",
                errorMessage = "What is wrong and how to fix it",
            )
            KdeTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Search",
                leadingIcon = AppIcons.Search,
                shape = ShapeTokens.pill,
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun TextFieldShowcasePreview() {
    KdeTheme { TextFieldShowcase() }
}
