/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

sealed interface AudioOutputCommand {
    data class SetVolume(val volume: Int) : AudioOutputCommand
    data class SetMuted(val isMuted: Boolean) : AudioOutputCommand
    data object Use : AudioOutputCommand
}
