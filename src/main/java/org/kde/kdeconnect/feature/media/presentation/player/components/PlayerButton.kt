/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.ui.graphics.vector.ImageVector

/** An extra button of the player. [isChecked] is null for the ones that aren't turned on and off. */
internal data class PlayerButton(
    val icon: ImageVector,
    val label: String,
    val isChecked: Boolean? = null,
    val onLongClick: (() -> Unit)? = null,
    val longClickLabel: String? = null,
    val onClick: () -> Unit,
)
