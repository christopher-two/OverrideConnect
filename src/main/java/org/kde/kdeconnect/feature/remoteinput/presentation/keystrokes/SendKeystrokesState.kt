/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget

data class SendKeystrokesState(
    val text: String = "",
    /** Null until they're read. */
    val targets: List<KeystrokeTarget>? = null,
)
