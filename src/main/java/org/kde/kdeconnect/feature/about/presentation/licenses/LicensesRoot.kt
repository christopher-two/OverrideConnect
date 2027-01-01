/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.licenses

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.shell.ScreenAction
import org.kde.kdeconnect.core.ui.shell.ScreenChrome
import org.kde.kdeconnect.core.ui.shell.ScreenChromeEffect
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LicensesRoot(
    paddingValues: PaddingValues,
    viewModel: LicensesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val topLabel = stringResource(R.string.scroll_to_top)
    val bottomLabel = stringResource(R.string.scroll_to_bottom)
    ScreenChromeEffect(
        remember(listState, coroutineScope, topLabel, bottomLabel) {
            ScreenChrome(
                actions = listOf(
                    ScreenAction(topLabel, AppIcons.ArrowUpward) {
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    },
                    ScreenAction(bottomLabel, AppIcons.ArrowDownward) {
                        val lastItem = listState.layoutInfo.totalItemsCount - 1
                        if (lastItem > 0) coroutineScope.launch { listState.animateScrollToItem(lastItem) }
                    },
                ),
            )
        }
    )

    LicensesScreen(state = state, listState = listState, paddingValues = paddingValues)
}

@Composable
fun LicensesScreen(
    state: LicensesState,
    listState: LazyListState,
    paddingValues: PaddingValues,
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = SpacingTokens.md,
            end = SpacingTokens.md,
            top = paddingValues.calculateTopPadding() + SpacingTokens.md,
            bottom = paddingValues.calculateBottomPadding() + SpacingTokens.md,
        ),
    ) {
        itemsIndexed(state.licenses) { index, license ->
            if (index > 0) HorizontalDivider(Modifier.padding(vertical = SpacingTokens.sm))
            Text(text = license, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@KdeThemePreviews
@Composable
private fun LicensesPreview() {
    KdeTheme {
        LicensesScreen(
            state = LicensesState(isLoading = false, licenses = listOf("GNU General Public License", "MIT License")),
            listState = rememberLazyListState(),
            paddingValues = PaddingValues(),
        )
    }
}
