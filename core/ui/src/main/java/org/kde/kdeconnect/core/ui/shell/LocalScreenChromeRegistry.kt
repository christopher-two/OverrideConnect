/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.runtime.staticCompositionLocalOf

/** Null where there is no shell, as in previews. */
val LocalScreenChromeRegistry = staticCompositionLocalOf<ScreenChromeRegistry?> { null }
