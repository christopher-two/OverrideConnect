/*
 * SPDX-FileCopyrightText: 2026 Youssef Al-Bor3y <youssefelbor3y@protonmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.inputdevicesreceiver

/** Where the cursor of the computer is while it's in this screen. */
class SharedCursor {
    /** The edge it came in through, or [NO_EDGE] if it isn't here. */
    var enterEdge = NO_EDGE

    // Trying to track cursor position here leads to unexpected behavior that makes our values don't match the actual position,
    // so as a workaround, we let `MouseReceiverPlugin` set them for us.
    var x = 0
    var y = 0

    companion object {
        const val NO_EDGE = 0
    }
}
