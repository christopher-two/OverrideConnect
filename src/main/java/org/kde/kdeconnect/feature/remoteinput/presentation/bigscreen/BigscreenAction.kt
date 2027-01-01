/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen

import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteKey

sealed interface BigscreenAction {
    data class Press(val key: RemoteKey) : BigscreenAction
    data class TypeText(val text: String) : BigscreenAction
}
