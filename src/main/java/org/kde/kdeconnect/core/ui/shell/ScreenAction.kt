/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * A button of the top bar, or a row of its overflow menu if it has no [icon].
 * @param isAlwaysShown keeps it out of the menu even if it has no icon
 */
data class ScreenAction(
    val label: String,
    val icon: ImageVector? = null,
    val isAlwaysShown: Boolean = false,
    val onClick: () -> Unit,
)
