/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

@Composable
fun ColorShowcase() {
    val scheme = MaterialTheme.colorScheme
    val pairs = listOf(
        Triple("primary", scheme.primary, scheme.onPrimary),
        Triple("primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer),
        Triple("secondaryContainer", scheme.secondaryContainer, scheme.onSecondaryContainer),
        Triple("tertiaryContainer", scheme.tertiaryContainer, scheme.onTertiaryContainer),
        Triple("errorContainer", scheme.errorContainer, scheme.onErrorContainer),
        Triple("surfaceBright: cards and rows", scheme.surfaceBright, scheme.onSurface),
        Triple("surfaceContainerHighest: floating", scheme.surfaceContainerHighest, scheme.onSurface),
        Triple("background: screens", scheme.background, scheme.onBackground),
    )
    ShowcaseSection("Color") {
        KdeGroup {
            pairs.forEach { (name, container, content) ->
                Surface(modifier = Modifier.fillMaxWidth(), color = container, contentColor = content) {
                    Text(
                        text = name,
                        modifier = Modifier.padding(SpacingTokens.md),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun ColorShowcasePreview() {
    KdeTheme { ColorShowcase() }
}
