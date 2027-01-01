/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.about.domain.model.AboutInfo
import org.kde.kdeconnect.feature.about.domain.model.Contributor
import org.kde.kdeconnect.feature.about.domain.model.ContributorRole
import org.kde.kdeconnect.feature.about.presentation.about.components.AboutActions
import org.kde.kdeconnect.feature.about.presentation.about.components.AppHeader
import org.kde.kdeconnect.feature.about.presentation.about.components.AuthorRow
import org.kde.kdeconnect.feature.about.presentation.about.components.FilmCatalogNotice
import org.kde.kdeconnect.feature.about.presentation.about.components.MainDevelopersCard
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AboutRoot(
    paddingValues: PaddingValues,
    onOpenLicenses: () -> Unit,
    onOpenEasterEgg: () -> Unit,
    viewModel: AboutViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val tripleTapDetector = remember { TripleTapDetector() }

    AboutScreen(
        state = state,
        onVersionClick = {
            context.getSystemService<ClipboardManager>()
                ?.setPrimaryClip(ClipData.newPlainText("Version", state.info.versionName))
            Toast.makeText(context, R.string.clipboard_toast, Toast.LENGTH_SHORT).show()
            if (tripleTapDetector.onTap(SystemClock.elapsedRealtime())) onOpenEasterEgg()
        },
        onOpenUrl = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) },
        onOpenLicenses = onOpenLicenses,
        paddingValues = paddingValues,
    )
}

/** It has no top bar, as the name of the app is its title. */
@Composable
fun AboutScreen(
    state: AboutState,
    onVersionClick: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenLicenses: () -> Unit,
    paddingValues: PaddingValues,
) {
    val info = state.info
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        contentPadding = PaddingValues(
            top = paddingValues.calculateTopPadding() + SpacingTokens.lg,
            // Extra room so the last item is not covered by the floating bottom toolbar
            bottom = paddingValues.calculateBottomPadding() + 120.dp,
        ),
    ) {
        item { AppHeader(versionName = info.versionName, onClick = onVersionClick) }
        item {
            AboutActions(
                onReportBug = { onOpenUrl(info.bugReportUrl) },
                onOpenSourceCode = { onOpenUrl(info.sourceCodeUrl) },
                onOpenLicenses = onOpenLicenses,
            )
        }
        item { MainDevelopersCard(developers = info.mainDevelopers) }
        item { PreferenceCategory(title = stringResource(R.string.authors)) }
        itemsIndexed(info.authors) { index, author ->
            AuthorRow(
                author = author,
                modifier = Modifier
                    .padding(horizontal = SpacingTokens.md)
                    .clip(segmentShape(index, info.authors.size)),
            )
        }
        item {
            Text(
                text = stringResource(R.string.everyone_else),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = SpacingTokens.lg, vertical = SpacingTokens.xs),
            )
        }
        if (info.usesFilmCatalog) {
            item { FilmCatalogNotice() }
        }
    }
}

@KdeThemePreviews
@Composable
private fun AboutPreview() {
    KdeTheme {
        AboutScreen(
            state = AboutState(
                AboutInfo(
                    versionName = "1.0",
                    bugReportUrl = "",
                    sourceCodeUrl = "",
                    mainDevelopers = listOf(Contributor("Override", ContributorRole.DevelopmentCompany)),
                    authors = listOf(
                        Contributor("Konqi", ContributorRole.MaintainerAndDeveloper),
                        Contributor("Katie", ContributorRole.Developer),
                    ),
                    usesFilmCatalog = true,
                )
            ),
            onVersionClick = {},
            onOpenUrl = {},
            onOpenLicenses = {},
            paddingValues = PaddingValues(),
        )
    }
}
