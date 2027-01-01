/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.core.designsystem.components.KdeTopAppBar
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

private val MinColumnWidth = 360.dp

/** The gallery of the design system. Only in debug builds; see docs/compose-components.md. */
class ShowcaseActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setComposeContent {
            Scaffold(
                topBar = {
                    KdeTopAppBar(
                        title = "Design system",
                        subTitle = "Showcase",
                        navIconDescription = "Close",
                        navIconOnClick = ::finish,
                    )
                },
            ) { paddingValues ->
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(MinColumnWidth),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = paddingValues,
                    verticalItemSpacing = SpacingTokens.md,
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
                ) {
                    item { ColorShowcase() }
                    item { TypographyShowcase() }
                    item { ShapeShowcase() }
                    item { ButtonShowcase() }
                    item { RowShowcase() }
                    item { TextFieldShowcase() }
                }
            }
        }
    }
}
