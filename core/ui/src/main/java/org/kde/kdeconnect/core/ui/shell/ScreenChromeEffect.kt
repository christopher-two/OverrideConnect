/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/** Hands [chrome] to the shell for as long as the screen is on show. */
@Composable
fun ScreenChromeEffect(chrome: ScreenChrome) {
    val registry = LocalScreenChromeRegistry.current ?: return
    val owner = LocalScreenChromeOwner.current
    DisposableEffect(registry, owner, chrome) {
        registry.register(owner, chrome)
        onDispose { registry.unregister(owner, chrome) }
    }
}
