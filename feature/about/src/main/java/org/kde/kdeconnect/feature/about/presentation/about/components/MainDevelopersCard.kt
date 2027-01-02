/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.about.R
import org.kde.kdeconnect.feature.about.domain.model.Contributor
import org.kde.kdeconnect.feature.about.domain.model.ContributorRole

@Composable
internal fun MainDevelopersCard(developers: List<Contributor>) {
    KdeGroup {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceBright)
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(R.string.main_developer),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))
            developers.forEach { developer ->
                Column(modifier = Modifier.padding(vertical = SpacingTokens.sm)) {
                    Text(
                        text = developer.name,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(developer.role.nameRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun MainDevelopersCardPreview() {
    KdeTheme {
        MainDevelopersCard(developers = listOf(Contributor("Override", ContributorRole.DevelopmentCompany)))
    }
}
