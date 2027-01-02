/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.trustednetworks.R

private val HeroVerticalPadding = 28.dp
private val BadgeSize = 96.dp
private val BadgeIconSize = 40.dp

/** Explains which networks are trusted at the moment. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TrustedNetworksHero(
    isAnyNetworkTrusted: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ShapeTokens.hero,
        color = MaterialTheme.colorScheme.surfaceBright,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = SpacingTokens.lg, vertical = HeroVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KdeShapeBadge(size = BadgeSize, containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Icon(
                    imageVector = AppIcons.Wifi,
                    contentDescription = null,
                    modifier = Modifier.size(BadgeIconSize),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(SpacingTokens.md))
            Text(
                text = stringResource(
                    if (isAnyNetworkTrusted) R.string.trusted_hero_any_title else R.string.trusted_hero_only_title
                ),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(SpacingTokens.sm))
            Text(
                text = stringResource(
                    if (isAnyNetworkTrusted) R.string.trusted_hero_any_desc else R.string.trusted_hero_only_desc
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun TrustedNetworksHeroPreview() {
    KdeTheme {
        TrustedNetworksHero(isAnyNetworkTrusted = true)
    }
}
