/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

/** One entry of a [KdeDropdownMenu]. [selected] is only set in menus that pick one of several values. */
data class KdeMenuItem(
    val text: String,
    val selected: Boolean? = null,
    val onClick: () -> Unit,
)
