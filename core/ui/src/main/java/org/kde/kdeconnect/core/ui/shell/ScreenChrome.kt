/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.runtime.Immutable
import org.kde.kdeconnect.core.designsystem.components.KdeFabMenuItem

/** What a screen asks the shell to draw around it. */
@Immutable
data class ScreenChrome(
    val title: String? = null,
    val subtitle: String? = null,
    val actions: List<ScreenAction> = emptyList(),
    val fabMenuItems: List<KdeFabMenuItem> = emptyList(),
    val fab: ScreenFab? = null,
    /** Hides the bars of the shell. The screen has to hide those of the system. */
    val isFullscreen: Boolean = false,
)
