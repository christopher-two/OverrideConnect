/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

@Composable
fun TypographyShowcase() {
    val typography = MaterialTheme.typography
    val styles = listOf(
        "headlineLarge" to typography.headlineLarge,
        "headlineMedium" to typography.headlineMedium,
        "headlineSmall" to typography.headlineSmall,
        "titleLarge" to typography.titleLarge,
        "titleMedium" to typography.titleMedium,
        "bodyLarge" to typography.bodyLarge,
        "bodyMedium" to typography.bodyMedium,
        "bodySmall" to typography.bodySmall,
        "labelLarge" to typography.labelLarge,
    )
    ShowcaseSection("Typography") {
        Column(
            modifier = Modifier.padding(horizontal = SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            styles.forEach { (name, style) -> Text(text = name, style = style) }
        }
    }
}

@KdeThemePreviews
@Composable
private fun TypographyShowcasePreview() {
    KdeTheme { TypographyShowcase() }
}
