/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.Home

/** The keys that have a button or a gesture of their own. */
enum class RemoteKey {
    Left,
    Right,
    Up,
    Down,
    Select,
    Home,
    Back,
    Close,
    ShowDesktop,
    PreviousWorkspace,
    NextWorkspace,
}
