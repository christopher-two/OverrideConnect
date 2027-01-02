/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer

import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet

data class DigitizerState(
    /** Null until it's read. */
    val tablet: DrawingTablet? = null,
    val isFullscreen: Boolean = false,
)
