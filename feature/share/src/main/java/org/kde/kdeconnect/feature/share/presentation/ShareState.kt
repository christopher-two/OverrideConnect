/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent

data class ShareState(
    val content: SharedContent,
    /** The name of the first file, if files are shared and it's known. */
    val fileName: String? = null,
    val targets: List<ShareTarget> = emptyList(),
    val isRefreshing: Boolean = false,
    /** The device was chosen beforehand, so there is nothing to ask. */
    val isTargetChosen: Boolean = false,
)
