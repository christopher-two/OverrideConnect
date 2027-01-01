/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.outputs

import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand

sealed interface AudioOutputsAction {
    data class Send(val outputId: String, val command: AudioOutputCommand) : AudioOutputsAction
}
