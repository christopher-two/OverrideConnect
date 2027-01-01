/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

/** Shell of a screen that is alone in its activity, and so has no destinations to show. */
@Composable
fun StandaloneShell(
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val chromeRegistry = remember { ScreenChromeRegistry() }
    val owner = LocalScreenChromeOwner.current
    Scaffold(
        topBar = { ShellTopBar(chrome = chromeRegistry[owner] ?: ScreenChrome(), onBack = onBack) },
    ) { paddingValues ->
        CompositionLocalProvider(LocalScreenChromeRegistry provides chromeRegistry) {
            content(paddingValues)
        }
    }
}
