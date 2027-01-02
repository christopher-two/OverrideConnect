/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.kde.kdeconnect.core.device.DeviceStatus

/** What can be controlled of the media of a device. */
data class MediaRemote(
    val device: DeviceStatus,
    val players: List<Player>,
    /** The player to start with, if none was chosen. */
    val mainPlayerName: String?,
    /** How far a jump goes. */
    val stepMs: Long,
    val hasOutputs: Boolean,
    /** Whether the other device takes the keys that are typed here. */
    val canType: Boolean,
    val canOpenPages: Boolean,
) {
    fun player(name: String): Player? = players.find { it.name == name }
}
