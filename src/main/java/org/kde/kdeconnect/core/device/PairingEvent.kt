/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

/** Something that happened while pairing with a device. */
sealed interface PairingEvent {

    /** The other device asked for it, and its notification is already on show. */
    data object RequestedByPeer : PairingEvent

    data object Paired : PairingEvent

    /** @param message why, in the language of the user */
    data class Failed(val message: String) : PairingEvent

    data object Unpaired : PairingEvent
}
