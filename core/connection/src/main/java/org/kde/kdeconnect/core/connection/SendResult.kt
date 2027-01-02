/*
 * SPDX-FileCopyrightText: 2027 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

/** What came of sending a packet through a [BaseLink]. */
enum class SendResult {
    /** The packet was sent. If its payload is sent from another thread, that could still fail. */
    SENT,

    /** The packet couldn't be sent, so it can be sent using another link. */
    NOT_SENT,

    /** The packet was sent, but sending its payload failed. */
    PAYLOAD_FAILED,
}
