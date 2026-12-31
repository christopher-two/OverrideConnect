/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.screen.about

import androidx.compose.material3.contentColorFor
import android.content.ClipData
import android.content.ClipboardManager
import android.os.SystemClock
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import org.kde.kdeconnect.extensions.safeDrawingBottomPadding
import org.kde.kdeconnect.ui.about.AboutData
import org.kde.kdeconnect.ui.about.AboutPerson
import org.kde.kdeconnect.ui.about.applicationAboutData
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.plugins.mpris.catalog.catalogAvailable
import org.kde.kdeconnect.ui.compose.KdeShapeBadge
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.components.KdeThemePreviews
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect_tp.R

@Composable
fun AboutScreen(
    aboutData: AboutData,
    onEasterEggTriggered: () -> Unit,
    onReportBugClicked: () -> Unit,
    onDonateClicked: () -> Unit,
    onSourceCodeClicked: () -> Unit,
    onLicensesClicked: () -> Unit,
    onWebsiteClicked: () -> Unit
) {
    val bottomPadding = safeDrawingBottomPadding()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(
            top = 24.dp,
            // Extra room so the last item is not covered by the floating bottom toolbar.
            bottom = bottomPadding.calculateBottomPadding() + 120.dp
        )
    ) {
        item {
            AppInfoHeader(
                aboutData = aboutData,
                onEasterEggTriggered = onEasterEggTriggered
            )
        }

        item {
            ActionTiles(
                aboutData = aboutData,
                onReportBugClicked = onReportBugClicked,
                onSourceCodeClicked = onSourceCodeClicked,
                onLicensesClicked = onLicensesClicked,
            )
        }

        item {
            MainDeveloperGroup()
        }

        item {
            PreferenceCategory(title = stringResource(id = R.string.authors))
        }

        itemsIndexed(aboutData.authors) { index, author ->
            AuthorRow(
                author = author,
                shape = segmentShape(index, aboutData.authors.size),
            )
        }

        aboutData.authorsFooterText?.let { footerResId ->
            item {
                Text(
                    text = stringResource(id = footerResId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }

        // The film service asks to be named, with its logo, where the app is described
        if (catalogAvailable) {
            item {
                // Smaller than the app's own logo, as its terms require, and in the colors TMDB publishes it in
                Image(
                    painter = painterResource(R.drawable.ic_tmdb_logo),
                    contentDescription = "TMDB",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 4.dp)
                        .wrapContentWidth()
                )
            }
            item {
                Text(
                    text = stringResource(R.string.tmdb_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }

        // Donate and website are not part of the tiles; they stay reachable as text buttons.
        if (aboutData.donateURL != null || aboutData.websiteURL != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (aboutData.websiteURL != null) {
                        TextButton(onClick = onWebsiteClicked) {
                            Text(stringResource(R.string.website))
                        }
                    }
                    if (aboutData.donateURL != null) {
                        TextButton(onClick = onDonateClicked) {
                            Text(stringResource(R.string.donate))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppInfoHeader(
    aboutData: AboutData,
    onEasterEggTriggered: () -> Unit
) {
    var tapCount by remember { mutableIntStateOf(0) }
    var firstTapMillis by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable {
                val clipboard = context.getSystemService<ClipboardManager>()!!
                clipboard.setPrimaryClip(ClipData.newPlainText("Version", aboutData.versionName))
                Toast.makeText(context, R.string.clipboard_toast, Toast.LENGTH_SHORT).show()

                val currentMillis = SystemClock.elapsedRealtime()
                if (firstTapMillis == null) {
                    firstTapMillis = currentMillis
                }

                tapCount++

                if (tapCount == 3) {
                    if (currentMillis - firstTapMillis!! <= 500) {
                        onEasterEggTriggered()
                    }
                    tapCount = 0
                    firstTapMillis = null
                } else if (currentMillis - firstTapMillis!! > 500) {
                    tapCount = 1
                    firstTapMillis = currentMillis
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KdeShapeBadge(
            size = 128.dp,
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            // Only the Override logo glyph, tinted to the badge content colour (no launcher background).
            Icon(
                painter = painterResource(id = R.drawable.ic_override_24dp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(72.dp)
            )
        }
        Text(
            text = stringResource(aboutData.name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(id = R.string.about_version_line, aboutData.versionName),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private class ActionItem(
    @StringRes val textRes: Int,
    val icon: ImageVector,
    val containerColor: Color,
    val onClick: () -> Unit,
)

@Composable
private fun ActionTiles(
    aboutData: AboutData,
    onReportBugClicked: () -> Unit,
    onSourceCodeClicked: () -> Unit,
    onLicensesClicked: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val actions = buildList {
        if (aboutData.bugURL != null) {
            add(ActionItem(R.string.report_bug, AppIcons.BugReport, colors.tertiaryContainer, onReportBugClicked))
        }
        if (aboutData.sourceCodeURL != null) {
            add(ActionItem(R.string.source_code, AppIcons.Code, colors.secondaryContainer, onSourceCodeClicked))
        }
        add(ActionItem(R.string.licenses, AppIcons.Description, colors.surfaceBright, onLicensesClicked))
    }

    // Three tiles in a row; each label sits under its tile.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        actions.forEach { action ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = action.onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = action.containerColor,
                    contentColor = contentColorFor(action.containerColor),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(id = action.textRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * The main developer and the company behind the app, shown above the full authors list.
 */
@Composable
private fun MainDeveloperGroup() {
    KdeGroup {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceBright)
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(id = R.string.main_developer),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))

            AuthorItemRow(author = AboutPerson(name = "Christopher Alejandro Maldonado Chavez", task = R.string.developer))
            AuthorItemRow(author = AboutPerson(name = "Override", task = R.string.development_company))
        }
    }
}

@Composable
private fun AuthorRow(author: AboutPerson, shape: androidx.compose.ui.graphics.Shape) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceBright)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = author.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        if (author.task != null) {
            Text(
                text = stringResource(id = author.task),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AuthorItemRow(author: AboutPerson) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = author.name,
            style = MaterialTheme.typography.bodyLarge
        )
        if (author.task != null) {
            Text(
                text = stringResource(id = author.task),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@KdeThemePreviews
@Composable
private fun AboutScreenPreview() {
    val sampleAboutData = applicationAboutData
    KdeTheme(context = LocalContext.current) {
        Surface {
            AboutScreen(
                aboutData = sampleAboutData,
                onEasterEggTriggered = {},
                onReportBugClicked = {},
                onDonateClicked = {},
                onSourceCodeClicked = {},
                onLicensesClicked = {},
                onWebsiteClicked = {}
            )
        }
    }
}
