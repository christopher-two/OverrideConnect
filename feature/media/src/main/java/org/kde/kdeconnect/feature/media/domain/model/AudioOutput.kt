/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** Something of the other device that sounds. */
data class AudioOutput(
    val id: String,
    val name: String,
    val kind: OutputKind,
    val volume: Int,
    val maxVolume: Int,
    val isMuted: Boolean,
    val isInUse: Boolean,
)
